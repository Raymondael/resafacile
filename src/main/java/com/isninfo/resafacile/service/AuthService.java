package com.isninfo.resafacile.service;

import com.isninfo.resafacile.dto.ConnexionRequest;
import com.isninfo.resafacile.dto.InscriptionRequest;
import com.isninfo.resafacile.dto.TokenResponse;
import com.isninfo.resafacile.model.Role;
import com.isninfo.resafacile.model.Utilisateur;
import com.isninfo.resafacile.repository.UtilisateurRepository;
import com.isninfo.resafacile.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Épisode 10 : inscription et connexion.
 */
@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public Utilisateur inscrire(InscriptionRequest requete) {
        // On stocke l'EMPREINTE BCrypt, jamais le mot de passe.
        // Tout nouvel inscrit est USER. Un ADMIN se nomme à la main, dans la base.
        // Email déjà pris : la contrainte UNIQUE refuse -> 409 (GlobalExceptionHandler, épisode 8).
        Utilisateur nouveau = new Utilisateur(
                requete.email(),
                passwordEncoder.encode(requete.motDePasse()),
                Role.USER);
        return utilisateurRepository.save(nouveau);
    }

    public TokenResponse connecter(ConnexionRequest requete) {
        // Spring Security vérifie l'email ET le mot de passe (BCrypt) pour nous.
        // Mauvais identifiants : BadCredentialsException -> 401 (GlobalExceptionHandler).
        Authentication authentification = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(requete.email(), requete.motDePasse()));

        UserDetails utilisateur = (UserDetails) authentification.getPrincipal();
        return new TokenResponse(jwtService.genererToken(utilisateur), "Bearer", jwtService.dureeEnSecondes());
    }
}
