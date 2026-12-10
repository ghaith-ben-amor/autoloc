package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Component
public class ReservationMapper {

    public ReservationResponseDTO toDto(Reservation reservation) {
        Client client = reservation.getClient();
        Vehicule vehicule = reservation.getVehicule();
        Contrat contrat = reservation.getContrat();
        return new ReservationResponseDTO(reservation.getIdReservation(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(),
                client == null ? null : client.getIdClient(),
                client == null ? null : client.getNom(),
                client == null ? null : client.getPrenom(),
                vehicule == null ? null : vehicule.getIdVehicule(),
                vehicule == null ? null : vehicule.getImmatriculation(),
                contrat == null ? null : contrat.getIdContrat());
    }

    /** Recopie les attributs simples du DTO ; les associations sont gérées par le service. */
    public void updateEntity(ReservationRequestDTO dto, Reservation reservation) {
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        reservation.setStatut(dto.statut());
    }
}
