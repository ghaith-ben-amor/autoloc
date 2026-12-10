package tn.esprit.autoloc.web.dto;

public record ClientReservationsDTO(
        Long idClient,
        String nom,
        String prenom,
        Long nombreReservations) {
}
