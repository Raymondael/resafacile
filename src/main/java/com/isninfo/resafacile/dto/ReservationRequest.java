package com.isninfo.resafacile.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Épisode 9 : ce qu'on envoie pour réserver.
 * <p>
 * On envoie des IDENTIFIANTS (clientId, salleId), pas des objets complets :
 * le client et la salle existent déjà, le service ira les chercher.
 * Les dates arrivent en JSON au format ISO : "2027-03-15T09:00:00".
 */
public record ReservationRequest(

        @NotNull(message = "Le client est obligatoire")
        Long clientId,

        @NotNull(message = "La salle est obligatoire")
        Long salleId,

        @NotNull(message = "Le début est obligatoire")
        @Future(message = "Le début doit être dans le futur")
        LocalDateTime debut,

        @NotNull(message = "La fin est obligatoire")
        LocalDateTime fin,

        @Size(max = 255, message = "Le motif ne doit pas dépasser 255 caractères")
        String motif) {

    // Une règle qui concerne DEUX champs : on l'écrit comme une méthode.
    // Le nom commence par "is" : Bean Validation la lit comme une propriété "finApresDebut".
    @AssertTrue(message = "La fin doit être après le début")
    public boolean isFinApresDebut() {
        return debut == null || fin == null || fin.isAfter(debut);
    }
}
