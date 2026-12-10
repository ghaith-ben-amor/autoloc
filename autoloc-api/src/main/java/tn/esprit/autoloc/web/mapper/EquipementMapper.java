package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.EquipementRequestDTO;

@Component
public class EquipementMapper {

    public EquipementDTO toDto(Equipement equipement) {
        return new EquipementDTO(equipement.getIdEquipement(), equipement.getLibelle());
    }

    /** Recopie les attributs simples du DTO ; les associations sont gérées par le service. */
    public void updateEntity(EquipementRequestDTO dto, Equipement equipement) {
        equipement.setLibelle(dto.libelle());
    }
}
