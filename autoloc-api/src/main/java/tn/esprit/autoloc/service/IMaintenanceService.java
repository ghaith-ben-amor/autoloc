package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;

public interface IMaintenanceService {

    MaintenanceDTO create(MaintenanceRequestDTO dto);

    MaintenanceDTO findById(Long id);

    List<MaintenanceDTO> findAll();

    MaintenanceDTO update(Long id, MaintenanceRequestDTO dto);

    void deleteById(Long id);
}
