package com.isninfo.resafacile.service;

import com.isninfo.resafacile.dto.ReservationRequest;
import com.isninfo.resafacile.exception.ClientIntrouvableException;
import com.isninfo.resafacile.exception.CreneauIndisponibleException;
import com.isninfo.resafacile.model.Client;
import com.isninfo.resafacile.model.Reservation;
import com.isninfo.resafacile.model.Salle;
import com.isninfo.resafacile.repository.ClientRepository;
import com.isninfo.resafacile.repository.SalleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Épisode 9 : la règle « pas deux réservations sur le même créneau », testée contre MySQL.
 * Nécessite que MySQL soit démarré. @Transactional : tout est annulé après chaque test.
 */
@SpringBootTest
@Transactional
class ReservationServiceTest {

    // Un créneau de référence, loin dans le futur : 10h -> 12h
    private static final LocalDateTime DIX_HEURES = LocalDateTime.of(2030, 6, 10, 10, 0);
    private static final LocalDateTime MIDI = LocalDateTime.of(2030, 6, 10, 12, 0);

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private SalleRepository salleRepository;

    private Client client;
    private Salle salleA;
    private Salle salleB;

    @BeforeEach
    void preparer() {
        client = clientRepository.save(new Client(null, "Test Resa", "test.resa@example.com", null));
        salleA = salleRepository.save(new Salle(null, "Salle Test A", 10));
        salleB = salleRepository.save(new Salle(null, "Salle Test B", 4));
        reservationService.reserver(demande(salleA, DIX_HEURES, MIDI));
    }

    @Test
    void uneReservationRelieLeClientEtLaSalle() {
        Reservation resa = reservationService.reserver(
                demande(salleA, MIDI.plusHours(1), MIDI.plusHours(2)));

        assertThat(resa.getId()).isNotNull();
        assertThat(resa.getClient().getNom()).isEqualTo("Test Resa");
        assertThat(resa.getSalle().getNom()).isEqualTo("Salle Test A");
    }

    @Test
    void unCreneauQuiChevaucheEstRefuse() {
        // 11h -> 13h chevauche 10h -> 12h
        assertThatThrownBy(() -> reservationService.reserver(
                demande(salleA, DIX_HEURES.plusHours(1), MIDI.plusHours(1))))
                .isInstanceOf(CreneauIndisponibleException.class)
                .hasMessageContaining("Salle Test A");
    }

    @Test
    void unCreneauQuiEnglobeEstRefuse() {
        // 9h -> 13h englobe 10h -> 12h
        assertThatThrownBy(() -> reservationService.reserver(
                demande(salleA, DIX_HEURES.minusHours(1), MIDI.plusHours(1))))
                .isInstanceOf(CreneauIndisponibleException.class);
    }

    @Test
    void deuxCreneauxBordABordSontAcceptes() {
        // 12h -> 14h commence exactement quand l'autre finit : pas de chevauchement
        Reservation resa = reservationService.reserver(demande(salleA, MIDI, MIDI.plusHours(2)));

        assertThat(resa.getId()).isNotNull();
    }

    @Test
    void leMemeCreneauDansUneAutreSalleEstAccepte() {
        Reservation resa = reservationService.reserver(demande(salleB, DIX_HEURES, MIDI));

        assertThat(resa.getId()).isNotNull();
    }

    @Test
    void unClientInexistantEstRefuse() {
        ReservationRequest requete = new ReservationRequest(
                -1L, salleB.getId(), DIX_HEURES, MIDI, null);

        assertThatThrownBy(() -> reservationService.reserver(requete))
                .isInstanceOf(ClientIntrouvableException.class);
    }

    private ReservationRequest demande(Salle salle, LocalDateTime debut, LocalDateTime fin) {
        return new ReservationRequest(client.getId(), salle.getId(), debut, fin, "Test");
    }
}
