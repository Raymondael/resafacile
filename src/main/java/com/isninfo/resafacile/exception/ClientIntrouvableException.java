package com.isninfo.resafacile.exception;

/**
 * Épisode 8 : exception métier lancée quand un client n'existe pas.
 * Épisode 9 : elle devient un cas particulier de RessourceIntrouvableException,
 * ce qui permet au handler de traiter tous les « introuvable » en une seule méthode.
 */
public class ClientIntrouvableException extends RessourceIntrouvableException {

    public ClientIntrouvableException(Long id) {
        super("Client introuvable : " + id);
    }
}
