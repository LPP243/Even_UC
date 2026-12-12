package ca.collegeuniversel.evenuc_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InscriptionRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
        String nom,

        @NotBlank(message = "Le courriel est obligatoire")
        @Email(message = "Format de courriel invalide")
        String courriel,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
        String motDePasse,

        @NotBlank(message = "Le rôle est obligatoire")
        @Pattern(regexp = "ETUDIANT|ORGANISATEUR", message = "Le rôle doit être ETUDIANT ou ORGANISATEUR")
        String role
) {}