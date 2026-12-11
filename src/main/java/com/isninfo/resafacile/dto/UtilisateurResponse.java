package com.isninfo.resafacile.dto;

/**
 * Épisode 10 : ce qu'on renvoie après une inscription. Jamais le mot de passe, même haché.
 */
public record UtilisateurResponse(Long id, String email, String role) {
}
