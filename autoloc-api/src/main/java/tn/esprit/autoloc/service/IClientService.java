package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ClientReservationsDTO;
import java.util.List;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.dto.ClientRequestDTO;

public interface IClientService {

    ClientDTO create(ClientRequestDTO dto);

    ClientDTO findById(Long id);

    List<ClientDTO> findAll();

    ClientDTO update(Long id, ClientRequestDTO dto);

    void deleteById(Long id);

    List<ClientDTO> addClients(List<ClientRequestDTO> dtos);

    List<ClientReservationsDTO> findTop5Clients();
}
