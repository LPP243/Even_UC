package ca.collegeuniversel.evenuc_api.dto;

import java.time.LocalDateTime;

public record InscriptionResponse(
        Integer id,
        Integer evenementId,
        String titre,
        String lieu,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        String statutEvenement,
        Integer etudiantId,
        String nomEtudiant,
        String courrielEtudiant,
        String statut,
        LocalDateTime dateDemande
) {}