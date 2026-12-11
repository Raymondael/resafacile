package com.isninfo.resafacile.controller;

import com.isninfo.resafacile.dto.ReservationRequest;
import com.isninfo.resafacile.dto.ReservationResponse;
import com.isninfo.resafacile.mapper.ReservationMapper;
import com.isninfo.resafacile.model.Reservation;
import com.isninfo.resafacile.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Épisode 9 : les réservations.
 * <p>
 * GET    /api/reservations              → toutes les réservations
 * GET    /api/reservations/1            → une réservation (404 si absente)
 * GET    /api/clients/1/reservations    → les réservations d'un client
 * POST   /api/reservations              → réserver (201, 400, 404 ou 409)
 * DELETE /api/reservations/1            → annuler (204 ou 404)
 */
@RestController
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations")
    public List<ReservationResponse> toutes() {
        return reservationService.trouverToutes().stream()
                .map(ReservationMapper::toResponse)
                .toList();
    }

    @GetMapping("/reservations/{id}")
    public ReservationResponse une(@PathVariable Long id) {
        return ReservationMapper.toResponse(reservationService.trouverParId(id));
    }

    @GetMapping("/clients/{clientId}/reservations")
    public List<ReservationResponse> duClient(@PathVariable Long clientId) {
        return reservationService.trouverParClient(clientId).stream()
                .map(ReservationMapper::toResponse)
                .toList();
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponse> reserver(@Valid @RequestBody ReservationRequest requete) {
        Reservation creee = reservationService.reserver(requete);
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservationMapper.toResponse(creee));
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> annuler(@PathVariable Long id) {
        reservationService.annuler(id);
        return ResponseEntity.noContent().build();
    }
}
