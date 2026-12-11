package com.isninfo.resafacile.security;

import com.isninfo.resafacile.model.Role;
import com.isninfo.resafacile.model.Utilisateur;
import com.isninfo.resafacile.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Épisode 10 : la sécurité de bout en bout (vrais filtres, vraie base MySQL).
 * <p>
 * @WebMvcTest ne charge pas notre SecurityConfig : pour tester la sécurité,
 * on démarre toute l'application avec @SpringBootTest + @AutoConfigureMockMvc.
 * Nécessite que MySQL soit démarré. @Transactional : tout est annulé après chaque test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecuriteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void sansJetonOnRecoit401AuFormatErreurApi() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statut").value(401))
                .andExpect(jsonPath("$.chemin").value("/api/clients"));
    }

    @Test
    void laListeDesSallesResteOuverteATous() throws Exception {
        mockMvc.perform(get("/api/salles"))
                .andExpect(status().isOk());
    }

    @Test
    void inscriptionPuisConnexionDonneUnJetonQuiOuvreLaPorte() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.jwt@example.com","motDePasse":"MotDePasse123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());

        // Le mot de passe n'est PAS stocké en clair
        Utilisateur enBase = utilisateurRepository.findByEmail("test.jwt@example.com").orElseThrow();
        assertThat(enBase.getMotDePasse()).startsWith("$2").isNotEqualTo("MotDePasse123");

        String jeton = connecter("test.jwt@example.com", "MotDePasse123");

        mockMvc.perform(get("/api/clients").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk());
    }

    @Test
    void unMauvaisMotDePasseRenvoie401() throws Exception {
        creerUtilisateur("test.mdp@example.com", "MotDePasse123", Role.USER);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"test.mdp@example.com","motDePasse":"mauvais"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
    }

    @Test
    void unJetonModifieEstRefuse() throws Exception {
        creerUtilisateur("test.modif@example.com", "MotDePasse123", Role.USER);
        String jeton = connecter("test.modif@example.com", "MotDePasse123");
        // On change un caractère au milieu de la signature
        int milieu = jeton.lastIndexOf('.') + 10;
        char remplace = jeton.charAt(milieu) == 'A' ? 'B' : 'A';
        String jetonModifie = jeton.substring(0, milieu) + remplace + jeton.substring(milieu + 1);

        mockMvc.perform(get("/api/clients").header("Authorization", "Bearer " + jetonModifie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unUserNePeutPasSupprimer403() throws Exception {
        creerUtilisateur("test.user@example.com", "MotDePasse123", Role.USER);
        String jeton = connecter("test.user@example.com", "MotDePasse123");

        mockMvc.perform(delete("/api/clients/999").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.statut").value(403));
    }

    @Test
    void unAdminPeutSupprimer() throws Exception {
        creerUtilisateur("test.admin@example.com", "MotDePasse123", Role.ADMIN);
        String jeton = connecter("test.admin@example.com", "MotDePasse123");

        // Le client 999 n'existe pas : 404 prouve qu'on a PASSÉ la sécurité et atteint le contrôleur
        mockMvc.perform(delete("/api/clients/999").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isNotFound());
    }

    private void creerUtilisateur(String email, String motDePasse, Role role) {
        utilisateurRepository.save(new Utilisateur(email, passwordEncoder.encode(motDePasse), role));
    }

    private String connecter(String email, String motDePasse) throws Exception {
        String corps = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + motDePasse + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        // {"token":"xxx","type":"Bearer",...} : on extrait le jeton sans bibliothèque
        int debut = corps.indexOf("\"token\":\"") + 9;
        return corps.substring(debut, corps.indexOf('"', debut));
    }
}
