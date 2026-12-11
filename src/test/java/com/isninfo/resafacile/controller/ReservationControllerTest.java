package com.isninfo.resafacile.controller;

import com.isninfo.resafacile.dto.ReservationRequest;
import com.isninfo.resafacile.exception.CreneauIndisponibleException;
import com.isninfo.resafacile.exception.RessourceIntrouvableException;
import com.isninfo.resafacile.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Épisode 9 : la couche HTTP des réservations, SANS MySQL (service remplacé par une doublure).
 */
@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService reservationService;

    @Test
    void uneFinAvantLeDebutRenvoie400() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientId":1,"salleId":1,
                                 "debut":"2030-06-10T12:00:00","fin":"2030-06-10T10:00:00"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.finApresDebut").value("La fin doit être après le début"));

        verifyNoInteractions(reservationService);
    }

    @Test
    void unCreneauDejaPrisRenvoie409() throws Exception {
        when(reservationService.reserver(any(ReservationRequest.class)))
                .thenThrow(new CreneauIndisponibleException(
                        "La salle « Salle Atlantique » est déjà réservée sur ce créneau"));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientId":1,"salleId":1,
                                 "debut":"2030-06-10T10:00:00","fin":"2030-06-10T12:00:00"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("La salle « Salle Atlantique » est déjà réservée sur ce créneau"));
    }

    @Test
    void uneReservationInexistanteRenvoie404() throws Exception {
        when(reservationService.trouverParId(99L))
                .thenThrow(new RessourceIntrouvableException("Réservation introuvable : 99"));

        mockMvc.perform(get("/api/reservations/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Réservation introuvable : 99"));
    }
}
