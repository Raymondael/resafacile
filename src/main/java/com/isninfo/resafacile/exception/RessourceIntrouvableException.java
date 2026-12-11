package com.isninfo.resafacile.exception;

/**
 * Épisode 9 : « ce que tu demandes n'existe pas » (client, salle, réservation...).
 * Le GlobalExceptionHandler la transforme en 404.
 */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
