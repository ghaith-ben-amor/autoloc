package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    /**
     * Chaque jour à 1h : termine les locations dont la date de fin est passée et
     * rend les véhicules loués disponibles.
     */
    @Scheduled(cron = "${autoloc.cron.fin-de-location:0 0 1 * * *}")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdhui = LocalDate.now();
        List<Reservation> terminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdhui);

        terminees.forEach(reservation -> {
            reservation.setStatut(StatutReservation.TERMINEE);
            libererVehicule(reservation.getVehicule(), aujourdhui);
        });
        log.info("{} location(s) clôturée(s)", terminees.size());
    }

    /** Un véhicule en maintenance, ou déjà reparti dans une autre location, garde son statut. */
    private void libererVehicule(Vehicule vehicule, LocalDate aujourdhui) {
        if (vehicule == null || vehicule.getStatut() != StatutVehicule.LOUE) {
            return;
        }
        boolean autreLocationEnCours = reservationRepository
                .existsByVehiculeAndStatutAndDateDebutLessThanEqualAndDateFinGreaterThanEqual(
                        vehicule, StatutReservation.CONFIRMEE, aujourdhui, aujourdhui);
        if (!autreLocationEnCours) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
    }
}
