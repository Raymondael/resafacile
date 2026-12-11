package com.isninfo.resafacile.service;

import com.isninfo.resafacile.dto.ReservationRequest;
import com.isninfo.resafacile.exception.ClientIntrouvableException;
import com.isninfo.resafacile.exception.CreneauIndisponibleException;
import com.isninfo.resafacile.exception.RessourceIntrouvableException;
import com.isninfo.resafacile.model.Client;
import com.isninfo.resafacile.model.Reservation;
import com.isninfo.resafacile.model.Salle;
import com.isninfo.resafacile.repository.ClientRepository;
import com.isninfo.resafacile.repository.ReservationRepository;
import com.isninfo.resafacile.repository.SalleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Épisode 9 : la logique des réservations.
 * C'est ici que vit la règle métier : pas deux réservations de la même salle sur le même créneau.
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final SalleRepository salleRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              ClientRepository clientRepository,
                              SalleRepository salleRepository) {
        this.reservationRepository = reservationRepository;
        this.clientRepository = clientRepository;
        this.salleRepository = salleRepository;
    }

    public List<Reservation> trouverToutes() {
        return reservationRepository.findAllByOrderByDebutAsc();
    }

    public Reservation trouverParId(Long id) {
        return reservationRepository.findWithClientAndSalleById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation introuvable : " + id));
    }

    public List<Reservation> trouverParClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ClientIntrouvableException(clientId);
        }
        return reservationRepository.findByClientIdOrderByDebutAsc(clientId);
    }

    @Transactional
    public Reservation reserver(ReservationRequest requete) {
        // 1. Le client et la salle doivent exister (sinon 404)
        Client client = clientRepository.findById(requete.clientId())
                .orElseThrow(() -> new ClientIntrouvableException(requete.clientId()));
        Salle salle = salleRepository.findById(requete.salleId())
                .orElseThrow(() -> new RessourceIntrouvableException("Salle introuvable : " + requete.salleId()));

        // 2. La règle métier : la salle doit être libre sur ce créneau (sinon 409)
        boolean dejaPrise = reservationRepository.existsBySalleIdAndDebutBeforeAndFinAfter(
                salle.getId(), requete.fin(), requete.debut());
        if (dejaPrise) {
            throw new CreneauIndisponibleException(
                    "La salle « " + salle.getNom() + " » est déjà réservée sur ce créneau");
        }

        // 3. On relie les objets, et JPA écrit les clés étrangères client_id et salle_id
        Reservation reservation = new Reservation(client, salle, requete.debut(), requete.fin(), requete.motif());
        return reservationRepository.save(reservation);
    }

    public void annuler(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new RessourceIntrouvableException("Réservation introuvable : " + id);
        }
        reservationRepository.deleteById(id);
    }
}
