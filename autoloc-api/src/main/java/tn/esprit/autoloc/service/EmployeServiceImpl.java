package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;
    private final EmployeMapper employeMapper;

    @Override
    public EmployeDTO create(EmployeRequestDTO dto) {
        Employe employe = new Employe();
        employeMapper.updateEntity(dto, employe);
        affecterLiens(dto, employe);
        return employeMapper.toDto(employeRepository.save(employe));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeDTO findById(Long id) {
        return employeMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDTO> findAll() {
        return employeRepository.findAll().stream().map(employeMapper::toDto).toList();
    }

    @Override
    public EmployeDTO update(Long id, EmployeRequestDTO dto) {
        Employe employe = charger(id);
        employeMapper.updateEntity(dto, employe);
        affecterLiens(dto, employe);
        return employeMapper.toDto(employeRepository.save(employe));
    }

    @Override
    public void deleteById(Long id) {
        employeRepository.delete(charger(id));
    }

    private void affecterLiens(EmployeRequestDTO dto, Employe employe) {
        if (dto.idAgence() != null) {
            employe.setAgence(agenceRepository.findById(dto.idAgence())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.idAgence())));
        }
    }

    private Employe charger(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }
}
