package com.isninfo.resafacile.controller;

import com.isninfo.resafacile.dto.ConnexionRequest;
import com.isninfo.resafacile.dto.InscriptionRequest;
import com.isninfo.resafacile.dto.TokenResponse;
import com.isninfo.resafacile.dto.UtilisateurResponse;
import com.isninfo.resafacile.model.Utilisateur;
import com.isninfo.resafacile.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Épisode 10 : les deux seules adresses ouvertes à tous (voir SecurityConfig).
 * <p>
 * POST /auth/register → créer un compte  → 201 (ou 400, 409)
 * POST /auth/login    → obtenir un jeton → 200 (ou 401)
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UtilisateurResponse> inscrire(@Valid @RequestBody InscriptionRequest requete) {
        Utilisateur cree = authService.inscrire(requete);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UtilisateurResponse(cree.getId(), cree.getEmail(), cree.getRole().name()));
    }

    @PostMapping("/login")
    public TokenResponse connecter(@Valid @RequestBody ConnexionRequest requete) {
        return authService.connecter(requete);
    }
}
