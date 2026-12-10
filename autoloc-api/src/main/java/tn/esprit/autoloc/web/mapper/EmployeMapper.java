package tn.esprit.autoloc.web.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;

@Component
public class EmployeMapper {

    public EmployeDTO toDto(Employe employe) {
        Long idAgence = employe.getAgence() == null ? null : employe.getAgence().getIdAgence();
        return new EmployeDTO(employe.getIdEmploye(), employe.getNom(), employe.getPrenom(),
                employe.getRole(), idAgence);
    }

    /** Recopie les attributs simples du DTO ; les associations sont gérées par le service. */
    public void updateEntity(EmployeRequestDTO dto, Employe employe) {
        employe.setNom(dto.nom());
        employe.setPrenom(dto.prenom());
        employe.setRole(dto.role());
    }
}
