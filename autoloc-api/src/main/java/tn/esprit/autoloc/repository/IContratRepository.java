package tn.esprit.autoloc.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    Optional<Contrat> findFirstByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    // Mot-clé : contrats d'un client (contrat -> réservation -> client)
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    // JPQL : contrats valides dont la location se termine dans l'intervalle
    @Query("""
            select c from Contrat c
            join c.reservation r
            where c.valide = true
              and r.statut not in (tn.esprit.autoloc.domain.StatutReservation.ANNULEE,
                                   tn.esprit.autoloc.domain.StatutReservation.TERMINEE)
              and r.dateFin between :debut and :fin
            order by r.dateFin
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
