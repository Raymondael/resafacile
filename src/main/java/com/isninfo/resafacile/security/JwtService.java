package com.isninfo.resafacile.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Épisode 10 : fabrique et lit les jetons JWT.
 * <p>
 * Un JWT = trois parties séparées par des points : en-tête.contenu.signature.
 * Le contenu est LISIBLE par tout le monde (simple Base64) : on n'y met jamais de secret.
 * La signature, calculée avec notre clé, garantit que personne ne l'a modifié.
 */
@Service
public class JwtService {

    private final SecretKey cle;
    private final Duration duree;

    public JwtService(@Value("${resafacile.jwt.secret}") String secretBase64,
                      @Value("${resafacile.jwt.duree-minutes}") long dureeMinutes) {
        this.cle = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
        this.duree = Duration.ofMinutes(dureeMinutes);
    }

    public String genererToken(UserDetails utilisateur) {
        Instant maintenant = Instant.now();
        List<String> roles = utilisateur.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return Jwts.builder()
                .subject(utilisateur.getUsername())          // à qui appartient le jeton
                .claim("roles", roles)                       // information lisible, pas secrète
                .issuedAt(Date.from(maintenant))             // émis le...
                .expiration(Date.from(maintenant.plus(duree))) // valable jusqu'au...
                .signWith(cle)                               // signé avec notre clé (HS256 ou plus)
                .compact();
    }

    // Vérifie la signature ET la date d'expiration, puis renvoie l'email.
    // Lance une exception (JwtException) si le jeton est faux, modifié ou expiré.
    public String extraireEmail(String token) {
        return Jwts.parser()
                .verifyWith(cle)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public long dureeEnSecondes() {
        return duree.toSeconds();
    }
}
