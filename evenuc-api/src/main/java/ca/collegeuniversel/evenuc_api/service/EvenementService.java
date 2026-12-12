package ca.collegeuniversel.evenuc_api.service;

import ca.collegeuniversel.evenuc_api.dto.CategorieResponse;
import ca.collegeuniversel.evenuc_api.dto.EvenementRequest;
import ca.collegeuniversel.evenuc_api.dto.EvenementResponse;
import ca.collegeuniversel.evenuc_api.entity.Categorie;
import ca.collegeuniversel.evenuc_api.entity.Evenement;
import ca.collegeuniversel.evenuc_api.entity.Inscription;
import ca.collegeuniversel.evenuc_api.entity.Utilisateur;
import ca.collegeuniversel.evenuc_api.exception.ApiException;
import ca.collegeuniversel.evenuc_api.repository.CategorieRepository;
import ca.collegeuniversel.evenuc_api.repository.EvenementRepository;
import ca.collegeuniversel.evenuc_api.repository.InscriptionRepository;
import ca.collegeuniversel.evenuc_api.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EvenementService {

    private static final List<String> STATUTS_OCCUPANTS = List.of("CONFIRMEE", "PRESENT");
    private static final List<String> STATUTS_ACTIFS = List.of("EN_ATTENTE", "CONFIRMEE");

    private final EvenementRepository evenementRepository;
    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final InscriptionRepository inscriptionRepository;

    public EvenementService(
            EvenementRepository evenementRepository,
            CategorieRepository categorieRepository,
            UtilisateurRepository utilisateurRepository,
            InscriptionRepository inscriptionRepository) {
        this.evenementRepository = evenementRepository;
        this.categorieRepository = categorieRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    public List<CategorieResponse> listerCategories() {
        return categorieRepository.findAll().stream()
                .map(c -> new CategorieResponse(c.getId(), c.getNom()))
                .toList();
    }

    public List<EvenementResponse> listerEvenementsPublics(Integer categorieId, String recherche) {
        String filtreRecherche = (recherche == null || recherche.isBlank()) ? "" : recherche.trim().toLowerCase();
        return evenementRepository.findPublicEvenements(LocalDateTime.now(), categorieId, filtreRecherche)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EvenementResponse obtenirEvenement(Integer id) {
        Evenement event = evenementRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Événement introuvable"));
        return toResponse(event);
    }

    public List<EvenementResponse> listerMesEvenements(String courrielOrganisateur) {
        Utilisateur org = getUtilisateurByCourriel(courrielOrganisateur);
        return evenementRepository.findByOrganisateurIdOrderByDateDebutDesc(org.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EvenementResponse creerEvenement(EvenementRequest req, String courrielOrganisateur) {
        validerDates(req.dateDebut(), req.dateFin());
        Utilisateur org = getUtilisateurByCourriel(courrielOrganisateur);
        Categorie cat = categorieRepository.findById(req.categorieId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Catégorie invalide"));

        Evenement event = new Evenement();
        event.setTitre(req.titre().trim());
        event.setDescription(req.description() != null ? req.description().trim() : "");
        event.setLieu(req.lieu().trim());
        event.setDateDebut(req.dateDebut());
        event.setDateFin(req.dateFin());
        event.setCapacite(req.capacite());
        event.setStatut("PUBLIE");
        event.setOrganisateur(org);
        event.setCategorie(cat);

        return toResponse(evenementRepository.save(event));
    }

    @Transactional
    public EvenementResponse modifierEvenement(Integer id, EvenementRequest req, String courrielOrganisateur) {
        validerDates(req.dateDebut(), req.dateFin());
        Evenement event = getEvenementEtVerifierPropriete(id, courrielOrganisateur);
        Categorie cat = categorieRepository.findById(req.categorieId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Catégorie invalide"));

        long placesOccupees = inscriptionRepository.countByEvenementIdAndStatutIn(id, STATUTS_OCCUPANTS);
        if (req.capacite() < placesOccupees) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La capacité ne peut pas être inférieure au nombre de places déjà occupées (" + placesOccupees + ")");
        }

        event.setTitre(req.titre().trim());
        event.setDescription(req.description() != null ? req.description().trim() : "");
        event.setLieu(req.lieu().trim());
        event.setDateDebut(req.dateDebut());
        event.setDateFin(req.dateFin());
        event.setCapacite(req.capacite());
        event.setCategorie(cat);

        return toResponse(evenementRepository.save(event));
    }

    @Transactional
    public EvenementResponse annulerEvenement(Integer id, String courrielOrganisateur) {
        Evenement event = getEvenementEtVerifierPropriete(id, courrielOrganisateur);
        event.setStatut("ANNULE");

        List<Inscription> inscriptions = inscriptionRepository.findByEvenementIdOrderByDateDemandeAsc(id);
        for (Inscription ins : inscriptions) {
            if (STATUTS_ACTIFS.contains(ins.getStatut())) {
                ins.setStatut("ANNULEE");
            }
        }
        inscriptionRepository.saveAll(inscriptions);

        return toResponse(evenementRepository.save(event));
    }

    @Transactional
    public void supprimerEvenement(Integer id, String courrielOrganisateur) {
        Evenement event = getEvenementEtVerifierPropriete(id, courrielOrganisateur);
        if (inscriptionRepository.existsByEvenementId(id)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Impossible de supprimer un événement qui possède des inscriptions");
        }
        evenementRepository.delete(event);
    }

    private Evenement getEvenementEtVerifierPropriete(Integer id, String courrielOrganisateur) {
        Evenement event = evenementRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Événement introuvable"));
        Utilisateur org = getUtilisateurByCourriel(courrielOrganisateur);
        if (!event.getOrganisateur().getId().equals(org.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Vous ne pouvez pas modifier l'événement d'un autre organisateur");
        }
        return event;
    }

    private Utilisateur getUtilisateurByCourriel(String courriel) {
        return utilisateurRepository.findByCourriel(courriel)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));
    }

    private void validerDates(LocalDateTime debut, LocalDateTime fin) {
        if (!fin.isAfter(debut)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La date de fin doit être postérieure à la date de début");
        }
    }

    public EvenementResponse toResponse(Evenement event) {
        long confirmes = inscriptionRepository.countByEvenementIdAndStatutIn(event.getId(), List.of("CONFIRMEE"));
        long occupes = inscriptionRepository.countByEvenementIdAndStatutIn(event.getId(), STATUTS_OCCUPANTS);
        long restantes = Math.max(0, event.getCapacite() - occupes);

        return new EvenementResponse(
                event.getId(),
                event.getTitre(),
                event.getDescription(),
                event.getLieu(),
                event.getDateDebut(),
                event.getDateFin(),
                event.getCapacite(),
                restantes,
                confirmes,
                event.getStatut(),
                event.getCategorie().getId(),
                event.getCategorie().getNom(),
                event.getOrganisateur().getId(),
                event.getOrganisateur().getNom()
        );
    }
}