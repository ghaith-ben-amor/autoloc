package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ClientReservationsDTO;
import org.springframework.data.domain.PageRequest;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.dto.ClientRequestDTO;
import tn.esprit.autoloc.web.mapper.ClientMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    public ClientDTO create(ClientRequestDTO dto) {
        Client client = new Client();
        clientMapper.updateEntity(dto, client);
        client.setDateInscription(dto.dateInscription() == null ? LocalDate.now() : dto.dateInscription());
        return clientMapper.toDto(clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDTO findById(Long id) {
        return clientMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDTO> findAll() {
        return clientRepository.findAll().stream().map(clientMapper::toDto).toList();
    }

    @Override
    public ClientDTO update(Long id, ClientRequestDTO dto) {
        Client client = charger(id);
        clientMapper.updateEntity(dto, client);
        if (dto.dateInscription() != null) {
            client.setDateInscription(dto.dateInscription());
        }
        return clientMapper.toDto(clientRepository.save(client));
    }

    @Override
    public void deleteById(Long id) {
        clientRepository.delete(charger(id));
    }

    @Override
    public List<ClientDTO> addClients(List<ClientRequestDTO> dtos) {
        return dtos.stream().map(this::create).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientReservationsDTO> findTop5Clients() {
        return clientRepository.findClientsParNombreDeReservations(PageRequest.of(0, 5));
    }

    private Client charger(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
