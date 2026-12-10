package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.domain.CategorieVehicule;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findFirstByImmatriculation(String immatriculation);

    // JPQL : véhicules libres d'une ville et d'une catégorie sur une période
    @Query("""
            select v from Vehicule v
            where v.agence.ville = :ville
              and v.categorie = :categorie
              and v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE
              and not exists (
                  select r.idReservation from Reservation r
                  where r.vehicule = v
                    and r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                    and r.dateDebut <= :dateFin
                    and r.dateFin >= :dateDebut)
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("dateDebut") LocalDate dateDebut,
                                            @Param("dateFin") LocalDate dateFin);
}
