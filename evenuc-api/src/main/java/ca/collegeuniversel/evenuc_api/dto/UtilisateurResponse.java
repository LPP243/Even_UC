package ca.collegeuniversel.evenuc_api.dto;

import java.time.LocalDateTime;

public record UtilisateurResponse(
        Integer id,
        String nom,
        String courriel,
        String role,
        LocalDateTime dateCreation
) {}