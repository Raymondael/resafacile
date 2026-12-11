package com.isninfo.resafacile.service;

import com.isninfo.resafacile.model.Salle;
import com.isninfo.resafacile.repository.SalleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Épisode 9 : le service des salles, volontairement minimal.
 */
@Service
public class SalleService {

    private final SalleRepository salleRepository;

    public SalleService(SalleRepository salleRepository) {
        this.salleRepository = salleRepository;
    }

    public List<Salle> trouverToutes() {
        return salleRepository.findAll();
    }

    public Salle creerSalle(Salle nouvelle) {
        nouvelle.setId(null);
        return salleRepository.save(nouvelle);
    }
}
