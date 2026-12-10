package tn.esprit.autoloc.web.mapper;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

@Component
@RequiredArgsConstructor
public class VehiculeMapper {

    private final EquipementMapper equipementMapper;
    private final MaintenanceMapper maintenanceMapper;

    public VehiculeDTO toDto(Vehicule vehicule) {
        Long idAgence = vehicule.getAgence() == null ? null : vehicule.getAgence().getIdAgence();
        List<EquipementDTO> equipements = vehicule.getEquipements() == null ? List.of()
                : vehicule.getEquipements().stream().map(equipementMapper::toDto).toList();
        List<MaintenanceDTO> maintenances = vehicule.getMaintenances() == null ? List.of()
                : vehicule.getMaintenances().stream().map(maintenanceMapper::toDto).toList();
        return new VehiculeDTO(vehicule.getIdVehicule(), vehicule.getImmatriculation(), vehicule.getMarque(),
                vehicule.getModele(), vehicule.getCategorie(), vehicule.getTarifJournalier(),
                vehicule.getStatut(), idAgence, equipements, maintenances);
    }

    /** Recopie les attributs simples du DTO ; les associations sont gérées par le service. */
    public void updateEntity(VehiculeRequestDTO dto, Vehicule vehicule) {
        vehicule.setImmatriculation(dto.immatriculation());
        vehicule.setMarque(dto.marque());
        vehicule.setModele(dto.modele());
        vehicule.setCategorie(dto.categorie());
        vehicule.setTarifJournalier(dto.tarifJournalier());
        vehicule.setStatut(dto.statut());
    }
}
