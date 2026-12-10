package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Mot-clé : agences ayant au moins un contrat au-dessus d'un montant
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    // JPQL : chiffre d'affaires par agence (0 pour une agence sans contrat)
    @Query("""
            select new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(
                a.idAgence, a.nom, a.ville, coalesce(sum(c.montantTotal), 0.0bd))
            from Agence a
            left join a.vehicules v
            left join v.reservations r
            left join r.contrat c
            group by a.idAgence, a.nom, a.ville
            order by coalesce(sum(c.montantTotal), 0.0bd) desc
            """)
    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence();
}
