package com.isninfo.resafacile.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Épisode 8 : un seul endroit pour transformer les exceptions en réponses HTTP.
 * <p>
 * @RestControllerAdvice s'applique à TOUS les contrôleurs. Quand une exception
 * remonte d'un contrôleur, Spring cherche ici la méthode @ExceptionHandler qui
 * correspond à son type.
 * <p>
 * On ne gère volontairement PAS Exception.class : un « attrape-tout » intercepterait
 * aussi les 404 et 405 que Spring sait déjà traiter, et les transformerait en 500.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400 : un champ ne respecte pas les règles du DTO (@NotBlank, @Email...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> champsInvalides(MethodArgumentNotValidException ex,
                                                     HttpServletRequest requete) {
        Map<String, String> details = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erreur -> details.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Certains champs sont invalides", requete, details);
    }

    // 400 : le corps de la requête n'est pas un JSON lisible
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurApi> jsonIllisible(HttpMessageNotReadableException ex,
                                                   HttpServletRequest requete) {
        return reponse(HttpStatus.BAD_REQUEST,
                "Le corps de la requête n'est pas un JSON valide", requete, Map.of());
    }

    // 404 : la ressource demandée n'existe pas (client, salle, réservation...)
    // Épisode 9 : on attrape la classe MÈRE, donc ClientIntrouvableException aussi.
    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurApi> ressourceIntrouvable(RessourceIntrouvableException ex,
                                                          HttpServletRequest requete) {
        return reponse(HttpStatus.NOT_FOUND, ex.getMessage(), requete, Map.of());
    }

    // 409 : Épisode 9, la salle est déjà prise sur ce créneau (règle métier)
    @ExceptionHandler(CreneauIndisponibleException.class)
    public ResponseEntity<ErreurApi> creneauIndisponible(CreneauIndisponibleException ex,
                                                         HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT, ex.getMessage(), requete, Map.of());
    }

    // 409 : la base refuse la donnée. Par exemple un email déjà utilisé (contrainte UNIQUE),
    // ou, depuis l'épisode 9, un client qu'on supprime alors qu'il a des réservations (clé étrangère).
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> conflit(DataIntegrityViolationException ex,
                                             HttpServletRequest requete) {
        return reponse(HttpStatus.CONFLICT,
                "Conflit avec une donnée existante (par exemple : email déjà utilisé, "
                        + "ou client qui a encore des réservations)",
                requete, Map.of());
    }

    // 401 : Épisode 10, email ou mot de passe incorrect sur /auth/login.
    // Le même message dans les deux cas : on ne dit pas à un attaquant lequel des deux est faux.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErreurApi> identifiantsIncorrects(BadCredentialsException ex,
                                                            HttpServletRequest requete) {
        return reponse(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect", requete, Map.of());
    }

    // 401 : Épisode 10, aucun jeton valide (absent, modifié ou expiré).
    // Transmise par SecurityConfig (authenticationEntryPoint).
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErreurApi> nonAuthentifie(AuthenticationException ex,
                                                    HttpServletRequest requete) {
        return reponse(HttpStatus.UNAUTHORIZED,
                "Authentification requise : envoyez un jeton valide (Authorization: Bearer ...)",
                requete, Map.of());
    }

    // 403 : Épisode 10, connecté, mais pas le bon rôle (par exemple un USER qui supprime).
    // Transmise par SecurityConfig (accessDeniedHandler).
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurApi> accesRefuse(AccessDeniedException ex,
                                                 HttpServletRequest requete) {
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé : droits insuffisants", requete, Map.of());
    }

    private ResponseEntity<ErreurApi> reponse(HttpStatus statut, String message,
                                              HttpServletRequest requete,
                                              Map<String, String> details) {
        ErreurApi corps = new ErreurApi(
                LocalDateTime.now(),
                statut.value(),
                statut.getReasonPhrase(),
                message,
                requete.getRequestURI(),
                details);
        return ResponseEntity.status(statut).body(corps);
    }
}
