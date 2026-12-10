package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.web.dto.ClientReservationsDTO;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findFirstByNomAndPrenom(String nom, String prenom);

    // JPQL : clients classés par nombre de réservations (le Pageable limite au top N)
    @Query("""
            select new tn.esprit.autoloc.web.dto.ClientReservationsDTO(c.idClient, c.nom, c.prenom, count(r))
            from Reservation r
            join r.client c
            group by c.idClient, c.nom, c.prenom
            order by count(r) desc, c.idClient
            """)
    List<ClientReservationsDTO> findClientsParNombreDeReservations(Pageable pageable);
}
