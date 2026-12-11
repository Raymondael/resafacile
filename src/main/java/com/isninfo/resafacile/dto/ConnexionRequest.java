package com.isninfo.resafacile.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Épisode 10 : corps de POST /auth/login.
 */
public record ConnexionRequest(

        @NotBlank(message = "L'email est obligatoire")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String motDePasse) {
}
