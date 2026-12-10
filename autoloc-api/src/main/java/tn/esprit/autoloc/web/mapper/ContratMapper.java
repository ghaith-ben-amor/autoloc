package tn.esprit.autoloc.web.mapper;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;
import tn.esprit.autoloc.web.dto.PaiementDTO;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public ContratDTO toDto(Contrat contrat) {
        Long idReservation = contrat.getReservation() == null ? null
                : contrat.getReservation().getIdReservation();
        List<PaiementDTO> paiements = contrat.getPaiements() == null ? List.of()
                : contrat.getPaiements().stream().map(paiementMapper::toDto).toList();
        return new ContratDTO(contrat.getIdContrat(), contrat.getDateSignature(), contrat.getMontantTotal(),
                contrat.isValide(), idReservation, paiements);
    }

    /** Recopie les attributs simples du DTO ; les associations sont gérées par le service. */
    public void updateEntity(ContratRequestDTO dto, Contrat contrat) {
        contrat.setDateSignature(dto.dateSignature());
        contrat.setMontantTotal(dto.montantTotal());
        contrat.setValide(dto.valide());
    }
}
