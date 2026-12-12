package ca.collegeuniversel.evenuc_api.service;

import ca.collegeuniversel.evenuc_api.dto.InscriptionResponse;
import ca.collegeuniversel.evenuc_api.entity.Evenement;
import ca.collegeuniversel.evenuc_api.entity.Inscription;
import ca.collegeuniversel.evenuc_api.entity.Utilisateur;
import ca.collegeuniversel.evenuc_api.exception.ApiException;
import ca.collegeuniversel.evenuc_api.repository.EvenementRepository;
import ca.collegeuniversel.evenuc_api.repository.InscriptionRepository;
import ca.collegeuniversel.evenuc_api.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscriptionService {

    private static final List<String> STATUTS_OCCUPANTS = List.of("CONFIRMEE", "PRESENT");

    private final InscriptionRepository inscriptionRepository;
    private final EvenementRepository evenementRepository;
    private final UtilisateurRepository utilisateurRepository;

    public InscriptionService(
            InscriptionRepository inscriptionRepository,
            EvenementRepository evenementRepository,
            UtilisateurRepository utilisateurRepository) {
        this.inscriptionRepository = inscriptionRepository;
        this.evenementRepository = evenementRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public InscriptionResponse demanderInscription(Integer evenementId, String courrielEtudiant) {
        Utilisateur etudiant = getUtilisateur(courrielEtudiant);
        Evenement event = evenementRepository.findById(evenementId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Événement introuvable"));

        // R3: cannot register if cancelled, finished, or already started
        if (!"PUBLIE".equals(event.getStatut()) || !event.getDateDebut().isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Impossible de s'inscrire à un événement annulé, terminé ou déjà commencé");
        }

        // R2: duplicate registration -> 409 Conflict
        if (inscriptionRepository.existsByEtudiantIdAndEvenementId(etudiant.getId(), evenementId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Vous êtes déjà inscrit à cet événement");
        }

        Inscription ins = new Inscription();
        ins.setEtudiant(etudiant);
        ins.setEvenement(event);
        ins.setStatut("EN_ATTENTE");

        return toResponse(inscriptionRepository.save(ins));
    }

    public List<InscriptionResponse> mesInscriptions(String courrielEtudiant) {
        Utilisateur etudiant = getUtilisateur(courrielEtudiant);
        return inscriptionRepository.findByEtudiantIdOrderByDateDemandeDesc(etudiant.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<InscriptionResponse> inscriptionsPourEvenement(Integer evenementId, String courrielOrganisateur) {
        Utilisateur org = getUtilisateur(courrielOrganisateur);
        Evenement event = evenementRepository.findById(evenementId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Événement introuvable"));

        // R6: organizer ownership check
        if (!event.getOrganisateur().getId().equals(org.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Vous ne pouvez pas consulter les inscrits d'un autre organisateur");
        }

        return inscriptionRepository.findByEvenementIdOrderByDateDemandeAsc(evenementId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InscriptionResponse changerStatut(Integer inscriptionId, String nouveauStatut, String courrielActeur) {
        Utilisateur acteur = getUtilisateur(courrielActeur);
        Inscription ins = inscriptionRepository.findById(inscriptionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Inscription introuvable"));

        Evenement event = ins.getEvenement();
        String actuel = ins.getStatut();
        LocalDateTime maintenant = LocalDateTime.now();

        if ("ETUDIANT".equals(acteur.getRole())) {
            // R6: student can only modify their own registration
            if (!ins.getEtudiant().getId().equals(acteur.getId())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Vous ne pouvez pas modifier l'inscription d'un autre étudiant");
            }
            if (!"ANNULEE".equals(nouveauStatut)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Transition de statut non autorisée pour un étudiant");
            }
            if (!List.of("EN_ATTENTE", "CONFIRMEE").contains(actuel)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Impossible d'annuler cette inscription");
            }
            if (!event.getDateDebut().isAfter(maintenant)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Impossible d'annuler après le début de l'événement");
            }
            ins.setStatut("ANNULEE");
            return toResponse(inscriptionRepository.save(ins));
        }

        if ("ORGANISATEUR".equals(acteur.getRole())) {
            // R6: organizer must own the event
            if (!event.getOrganisateur().getId().equals(acteur.getId())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Vous ne pouvez pas gérer les inscriptions d'un autre organisateur");
            }

            switch (nouveauStatut) {
                case "CONFIRMEE" -> {
                    if (!"EN_ATTENTE".equals(actuel)) {
                        throw new ApiException(HttpStatus.BAD_REQUEST, "Transition invalide vers CONFIRMEE");
                    }
                    // R1: capacity check -> 409 Conflict
                    long placesOccupees = inscriptionRepository.countByEvenementIdAndStatutIn(event.getId(), STATUTS_OCCUPANTS);
                    if (placesOccupees >= event.getCapacite()) {
                        throw new ApiException(HttpStatus.CONFLICT, "La capacité maximale de l'événement est atteinte");
                    }
                    ins.setStatut("CONFIRMEE");
                }
                case "REFUSEE" -> {
                    if (!"EN_ATTENTE".equals(actuel)) {
                        throw new ApiException(HttpStatus.BAD_REQUEST, "Transition invalide vers REFUSEE");
                    }
                    ins.setStatut("REFUSEE");
                }
                case "PRESENT", "ABSENT" -> {
                    if (!"CONFIRMEE".equals(actuel)) {
                        throw new ApiException(HttpStatus.BAD_REQUEST, "Seule une inscription CONFIRMEE peut être marquée PRESENT ou ABSENT");
                    }
                    if (maintenant.isBefore(event.getDateDebut())) {
                        throw new ApiException(HttpStatus.BAD_REQUEST, "La présence ne peut pas être marquée avant le début de l'événement");
                    }
                    ins.setStatut(nouveauStatut);
                }
                default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Statut inconnu ou transition non permise");
            }

            return toResponse(inscriptionRepository.save(ins));
        }

        throw new ApiException(HttpStatus.FORBIDDEN, "Rôle non autorisé");
    }

    private Utilisateur getUtilisateur(String courriel) {
        return utilisateurRepository.findByCourriel(courriel)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
    }

    private InscriptionResponse toResponse(Inscription ins) {
        Evenement e = ins.getEvenement();
        Utilisateur u = ins.getEtudiant();
        return new InscriptionResponse(
                ins.getId(),
                e.getId(),
                e.getTitre(),
                e.getLieu(),
                e.getDateDebut(),
                e.getDateFin(),
                e.getStatut(),
                u.getId(),
                u.getNom(),
                u.getCourriel(),
                ins.getStatut(),
                ins.getDateDemande()
        );
    }
}