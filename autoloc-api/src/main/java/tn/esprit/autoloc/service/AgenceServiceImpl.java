package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceDTO create(AgenceRequestDTO dto) {
        Agence agence = new Agence();
        agenceMapper.updateEntity(dto, agence);
        return agenceMapper.toDto(agenceRepository.save(agence));
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDTO findById(Long id) {
        return agenceMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> findAll() {
        return agenceRepository.findAll().stream().map(agenceMapper::toDto).toList();
    }

    @Override
    public AgenceDTO update(Long id, AgenceRequestDTO dto) {
        Agence agence = charger(id);
        agenceMapper.updateEntity(dto, agence);
        return agenceMapper.toDto(agenceRepository.save(agence));
    }

    @Override
    public void deleteById(Long id) {
        agenceRepository.delete(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> findAgencesAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence() {
        return agenceRepository.calculerChiffreAffairesParAgence();
    }

    private Agence charger(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
