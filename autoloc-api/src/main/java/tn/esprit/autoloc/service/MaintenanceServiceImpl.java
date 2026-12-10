package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    public MaintenanceDTO create(MaintenanceRequestDTO dto) {
        verifier(dto);
        Maintenance maintenance = new Maintenance();
        maintenanceMapper.updateEntity(dto, maintenance);
        affecterLiens(dto, maintenance);
        return maintenanceMapper.toDto(maintenanceRepository.save(maintenance));
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceDTO findById(Long id) {
        return maintenanceMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceDTO> findAll() {
        return maintenanceRepository.findAll().stream().map(maintenanceMapper::toDto).toList();
    }

    @Override
    public MaintenanceDTO update(Long id, MaintenanceRequestDTO dto) {
        Maintenance maintenance = charger(id);
        verifier(dto);
        maintenanceMapper.updateEntity(dto, maintenance);
        affecterLiens(dto, maintenance);
        return maintenanceMapper.toDto(maintenanceRepository.save(maintenance));
    }

    @Override
    public void deleteById(Long id) {
        maintenanceRepository.delete(charger(id));
    }

    private void affecterLiens(MaintenanceRequestDTO dto, Maintenance maintenance) {
        if (dto.idVehicule() != null) {
            maintenance.setVehicule(vehiculeRepository.findById(dto.idVehicule())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.idVehicule())));
        }
    }

    private void verifier(MaintenanceRequestDTO dto) {
        if (dto.dateFin() != null && dto.dateFin().isBefore(dto.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
    }

    private Maintenance charger(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }
}
