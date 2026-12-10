package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO create(VehiculeRequestDTO dto) {
        Vehicule vehicule = new Vehicule();
        vehiculeMapper.updateEntity(dto, vehicule);
        affecterLiens(dto, vehicule);
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeRequestDTO dto) {
        Vehicule vehicule = charger(id);
        vehiculeMapper.updateEntity(dto, vehicule);
        affecterLiens(dto, vehicule);
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    public void deleteById(Long id) {
        vehiculeRepository.delete(charger(id));
    }

    @Override
    public List<VehiculeDTO> addVehicules(List<VehiculeRequestDTO> dtos) {
        return dtos.stream().map(this::create).toList();
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = charger(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
        }
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findFirstByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun véhicule avec l'immatriculation " + immatriculation));
        Maintenance maintenance = maintenanceRepository.findFirstByDescription(description)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune maintenance avec la description " + description));
        maintenance.setVehicule(vehicule);
        if (vehicule.getMaintenances() == null) {
            vehicule.setMaintenances(new ArrayList<>());
        }
        if (!vehicule.getMaintenances().contains(maintenance)) {
            vehicule.getMaintenances().add(maintenance);
        }
        return vehiculeMapper.toDto(vehicule);
    }

    private void affecterLiens(VehiculeRequestDTO dto, Vehicule vehicule) {
        if (dto.idAgence() != null) {
            vehicule.setAgence(agenceRepository.findById(dto.idAgence())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.idAgence())));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                      LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
        return vehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)
                .stream().map(vehiculeMapper::toDto).toList();
    }

    private Vehicule charger(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }
}
