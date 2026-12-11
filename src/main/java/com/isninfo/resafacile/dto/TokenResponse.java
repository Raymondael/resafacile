package com.isninfo.resafacile.dto;

/**
 * Épisode 10 : la réponse de /auth/login.
 * type = "Bearer" : c'est le mot à mettre devant le jeton dans l'en-tête Authorization.
 */
public record TokenResponse(String token, String type, long expireDansSecondes) {
}
