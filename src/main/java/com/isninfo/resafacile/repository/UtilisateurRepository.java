package com.isninfo.resafacile.repository;

import com.isninfo.resafacile.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Épisode 10 : l'accès à la table "utilisateurs".
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);
}
