package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeRequestDTO dto);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    List<VehiculeDTO> addVehicules(List<VehiculeRequestDTO> dtos);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                               LocalDate dateDebut, LocalDate dateFin);
}
