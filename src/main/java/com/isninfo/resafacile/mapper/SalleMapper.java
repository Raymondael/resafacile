package com.isninfo.resafacile.mapper;

import com.isninfo.resafacile.dto.SalleRequest;
import com.isninfo.resafacile.dto.SalleResponse;
import com.isninfo.resafacile.model.Salle;

/**
 * Épisode 9 : même principe que ClientMapper.
 */
public final class SalleMapper {

    private SalleMapper() {
    }

    public static Salle toEntity(SalleRequest requete) {
        Salle salle = new Salle();
        salle.setNom(requete.nom());
        salle.setCapacite(requete.capacite());
        return salle;
    }

    public static SalleResponse toResponse(Salle salle) {
        return new SalleResponse(salle.getId(), salle.getNom(), salle.getCapacite());
    }
}
