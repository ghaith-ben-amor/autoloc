package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    Optional<Contrat> findFirstByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    List<Contrat> findByValideTrueAndReservationStatutNotInAndReservationDateFinBetween(
            Collection<StatutReservation> statutsExclus, LocalDate debut, LocalDate fin);
}
