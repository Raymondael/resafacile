package com.isninfo.resafacile.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Épisode 10 : le « vigile » placé devant les contrôleurs.
 * <p>
 * À CHAQUE requête : s'il y a un en-tête « Authorization: Bearer xxx », on vérifie
 * le jeton et on dit à Spring Security qui est l'appelant. Sinon on laisse passer
 * SANS identité : c'est la configuration (SecurityConfig) qui décidera si c'est permis.
 * <p>
 * Volontairement PAS annoté @Component : il est créé dans SecurityConfig.
 * (Un filtre @Component serait AUSSI enregistré une seconde fois par Spring Boot.)
 */
public class JwtFilter extends OncePerRequestFilter {

    private static final String PREFIXE = "Bearer ";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete,
                                    HttpServletResponse reponse,
                                    FilterChain chaine) throws ServletException, IOException {

        String entete = requete.getHeader(HttpHeaders.AUTHORIZATION);

        if (entete != null && entete.startsWith(PREFIXE)) {
            String token = entete.substring(PREFIXE.length());
            try {
                String email = jwtService.extraireEmail(token);
                UserDetails utilisateur = userDetailsService.loadUserByUsername(email);

                // « Cette requête est faite par CET utilisateur, avec CES rôles »
                UsernamePasswordAuthenticationToken authentification =
                        new UsernamePasswordAuthenticationToken(utilisateur, null, utilisateur.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentification);
            } catch (JwtException | UsernameNotFoundException e) {
                // Jeton faux, modifié, expiré, ou utilisateur supprimé :
                // on ne fait rien, la requête continue SANS identité -> 401 plus loin.
                SecurityContextHolder.clearContext();
            }
        }

        chaine.doFilter(requete, reponse);
    }
}
