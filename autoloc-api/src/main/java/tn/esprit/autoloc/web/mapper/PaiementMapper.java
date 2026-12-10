package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.dto.PaiementRequestDTO;

@Component
public class PaiementMapper {

    public PaiementDTO toDto(Paiement paiement) {
        Long idContrat = paiement.getContrat() == null ? null : paiement.getContrat().getIdContrat();
        return new PaiementDTO(paiement.getIdPaiement(), paiement.getMontant(), paiement.getDatePaiement(),
                paiement.getModePaiement(), idContrat);
    }

    public Paiement toEntity(PaiementRequestDTO dto, Contrat contrat) {
        Paiement paiement = new Paiement();
        paiement.setMontant(dto.montant());
        paiement.setDatePaiement(dto.datePaiement());
        paiement.setModePaiement(dto.modePaiement());
        paiement.setContrat(contrat);
        return paiement;
    }
}
