package com.isninfo.resafacile.mapper;

import com.isninfo.resafacile.dto.ReservationResponse;
import com.isninfo.resafacile.model.Reservation;

/**
 * Épisode 9 : entité Reservation -> DTO de sortie.
 * <p>
 * getClient().getNom() lit un champ de l'objet LIÉ : il faut que le client
 * soit chargé. C'est le rôle de @EntityGraph dans ReservationRepository.
 */
public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getClient().getId(),
                reservation.getClient().getNom(),
                reservation.getSalle().getId(),
                reservation.getSalle().getNom(),
                reservation.getDebut(),
                reservation.getFin(),
                reservation.getMotif());
    }
}
