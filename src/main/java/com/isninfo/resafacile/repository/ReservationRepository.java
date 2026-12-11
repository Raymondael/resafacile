package com.isninfo.resafacile.repository;

import com.isninfo.resafacile.model.Reservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Épisode 9 : l'accès à la table "reservations".
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // @EntityGraph : « en chargeant les réservations, charge AUSSI le client et la salle,
    // dans la même requête (JOIN) ». C'est ce qui évite la LazyInitializationException.
    @EntityGraph(attributePaths = {"client", "salle"})
    List<Reservation> findAllByOrderByDebutAsc();

    @EntityGraph(attributePaths = {"client", "salle"})
    Optional<Reservation> findWithClientAndSalleById(Long id);

    @EntityGraph(attributePaths = {"client", "salle"})
    List<Reservation> findByClientIdOrderByDebutAsc(Long clientId);

    // La règle « pas deux réservations sur le même créneau », écrite comme un nom de méthode :
    // existe-t-il une réservation de CETTE salle qui commence avant ma fin
    // ET qui finit après mon début ? Si oui, les deux créneaux se chevauchent.
    boolean existsBySalleIdAndDebutBeforeAndFinAfter(Long salleId, LocalDateTime fin, LocalDateTime debut);
}
