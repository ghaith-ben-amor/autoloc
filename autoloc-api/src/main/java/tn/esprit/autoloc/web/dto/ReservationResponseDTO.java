package tn.esprit.autoloc.web.dto;

import java.time.LocalDate;
import tn.esprit.autoloc.domain.StatutReservation;

public record ReservationResponseDTO(
        Long idReservation,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutReservation statut,
        Long idClient,
        String nomClient,
        String prenomClient,
        Long idVehicule,
        String immatriculation,
        Long idContrat) {
}
