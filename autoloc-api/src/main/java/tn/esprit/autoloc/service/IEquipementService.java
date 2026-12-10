package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.EquipementRequestDTO;

public interface IEquipementService {

    EquipementDTO create(EquipementRequestDTO dto);

    EquipementDTO findById(Long id);

    List<EquipementDTO> findAll();

    EquipementDTO update(Long id, EquipementRequestDTO dto);

    void deleteById(Long id);
}
