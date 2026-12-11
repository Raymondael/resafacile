package com.isninfo.resafacile.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Épisode 10 : test unitaire pur du JwtService, SANS Spring et SANS MySQL.
 */
class JwtServiceTest {

    // 64 octets encodés en Base64 : clé de TEST uniquement
    private static final String CLE_TEST =
            "dGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3QtdGVzdC10ZXN0LXRlc3QtdGU=";
    private static final String AUTRE_CLE =
            "YXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXV0cmUtYXU=";

    private final UserDetails raymond = User.withUsername("raymond@example.com")
            .password("inutile-ici").roles("USER").build();

    @Test
    void unJetonGenereRedonneLEmail() {
        JwtService service = new JwtService(CLE_TEST, 60);

        String jeton = service.genererToken(raymond);

        assertThat(jeton.split("\\.")).hasSize(3);   // en-tête.contenu.signature
        assertThat(service.extraireEmail(jeton)).isEqualTo("raymond@example.com");
    }

    @Test
    void unJetonSigneAvecUneAutreCleEstRefuse() {
        String jetonEtranger = new JwtService(AUTRE_CLE, 60).genererToken(raymond);

        assertThatThrownBy(() -> new JwtService(CLE_TEST, 60).extraireEmail(jetonEtranger))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void unJetonExpireEstRefuse() {
        // Durée négative : le jeton est déjà expiré à sa création
        String jetonExpire = new JwtService(CLE_TEST, -1).genererToken(raymond);

        assertThatThrownBy(() -> new JwtService(CLE_TEST, 60).extraireEmail(jetonExpire))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
