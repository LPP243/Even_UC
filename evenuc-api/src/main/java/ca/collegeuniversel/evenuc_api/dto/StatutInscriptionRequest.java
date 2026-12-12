package ca.collegeuniversel.evenuc_api.dto;

import jakarta.validation.constraints.NotBlank;

public record StatutInscriptionRequest(
        @NotBlank(message = "Le statut est obligatoire")
        String statut
) {}