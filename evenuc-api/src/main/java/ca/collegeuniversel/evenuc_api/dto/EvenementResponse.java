package ca.collegeuniversel.evenuc_api.dto;

import java.time.LocalDateTime;

public record EvenementResponse(
        Integer id,
        String titre,
        String description,
        String lieu,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        Integer capacite,
        long placesRestantes,
        long inscritsConfirmes,
        String statut,
        Integer categorieId,
        String categorie,
        Integer organisateurId,
        String organisateur
) {}