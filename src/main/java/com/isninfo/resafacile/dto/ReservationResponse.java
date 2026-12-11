package com.isninfo.resafacile.dto;

import java.time.LocalDateTime;

/**
 * Épisode 9 : ce que l'API renvoie pour une réservation.
 * <p>
 * Une réponse « à plat » : on recopie le nom du client et de la salle,
 * au lieu d'imbriquer les objets. Pas d'objet imbriqué = pas de boucle infinie.
 */
public record ReservationResponse(
        Long id,
        Long clientId,
        String clientNom,
        Long salleId,
        String salleNom,
        LocalDateTime debut,
        LocalDateTime fin,
        String motif) {
}
