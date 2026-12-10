package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import java.math.BigDecimal;
import java.util.List;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;

public interface IAgenceService {

    AgenceDTO create(AgenceRequestDTO dto);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    AgenceDTO update(Long id, AgenceRequestDTO dto);

    void deleteById(Long id);

    List<AgenceDTO> findAgencesAvecContratSuperieurA(BigDecimal montant);

    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence();
}
