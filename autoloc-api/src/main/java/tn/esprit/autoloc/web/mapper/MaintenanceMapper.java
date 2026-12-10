package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;

@Component
public class MaintenanceMapper {

    public MaintenanceDTO toDto(Maintenance maintenance) {
        Long idVehicule = maintenance.getVehicule() == null ? null : maintenance.getVehicule().getIdVehicule();
        return new MaintenanceDTO(maintenance.getIdMaintenance(), maintenance.getDateDebut(),
                maintenance.getDateFin(), maintenance.getDescription(), idVehicule);
    }

    /** Recopie les attributs simples du DTO ; les associations sont gérées par le service. */
    public void updateEntity(MaintenanceRequestDTO dto, Maintenance maintenance) {
        maintenance.setDateDebut(dto.dateDebut());
        maintenance.setDateFin(dto.dateFin());
        maintenance.setDescription(dto.description());
    }
}
