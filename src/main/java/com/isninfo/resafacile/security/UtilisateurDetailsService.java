package com.isninfo.resafacile.security;

import com.isninfo.resafacile.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Épisode 10 : explique à Spring Security COMMENT trouver un utilisateur.
 * <p>
 * Spring Security ne connaît pas notre table. Il nous pose une seule question :
 * « donne-moi l'utilisateur qui a cet identifiant ». On répond avec un UserDetails :
 * identifiant, empreinte du mot de passe, rôles.
 */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return utilisateurRepository.findByEmail(email)
                .map(u -> User.withUsername(u.getEmail())
                        .password(u.getMotDePasse())
                        .roles(u.getRole().name())   // USER -> autorité "ROLE_USER"
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + email));
    }
}
