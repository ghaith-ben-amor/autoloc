package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;

public interface IEmployeService {

    EmployeDTO create(EmployeRequestDTO dto);

    EmployeDTO findById(Long id);

    List<EmployeDTO> findAll();

    EmployeDTO update(Long id, EmployeRequestDTO dto);

    void deleteById(Long id);
}
