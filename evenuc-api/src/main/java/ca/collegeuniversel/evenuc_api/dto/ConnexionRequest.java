package ca.collegeuniversel.evenuc_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ConnexionRequest(
        @NotBlank(message = "Le courriel est obligatoire")
        @Email(message = "Format de courriel invalide")
        String courriel,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String motDePasse
) {}