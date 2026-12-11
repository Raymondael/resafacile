package com.isninfo.resafacile.exception;

/**
 * Épisode 9 : la salle est déjà réservée sur ce créneau.
 * Le GlobalExceptionHandler la transforme en 409 (Conflit).
 */
public class CreneauIndisponibleException extends RuntimeException {

    public CreneauIndisponibleException(String message) {
        super(message);
    }
}
