package ca.collegeuniversel.evenuc_api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record EvenementRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
        String titre,

        @Size(max = 2000, message = "La description est trop longue")
        String description,

        @NotBlank(message = "Le lieu est obligatoire")
        @Size(max = 150, message = "Le lieu ne doit pas dépasser 150 caractères")
        String lieu,

        @NotNull(message = "La date de début est obligatoire")
        @Future(message = "La date de début doit être dans le futur")
        LocalDateTime dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        @Future(message = "La date de fin doit être dans le futur")
        LocalDateTime dateFin,

        @NotNull(message = "La capacité est obligatoire")
        @Positive(message = "La capacité doit être supérieure à 0")
        Integer capacite,

        @NotNull(message = "La catégorie est obligatoire")
        Integer categorieId
) {}