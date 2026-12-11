package com.isninfo.resafacile.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Épisode 9 : ce qu'on envoie pour créer une salle.
 */
public record SalleRequest(

        @NotBlank(message = "Le nom de la salle est obligatoire")
        String nom,

        @Min(value = 1, message = "La capacité doit être d'au moins 1 personne")
        int capacite) {
}
