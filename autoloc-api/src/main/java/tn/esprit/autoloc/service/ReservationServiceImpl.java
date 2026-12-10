package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationResponseDTO create(ReservationRequestDTO dto) {
        verifier(dto);
        Reservation reservation = new Reservation();
        reservationMapper.updateEntity(dto, reservation);
        affecterLiens(dto, reservation);
        return reservationMapper.toDto(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public ReservationResponseDTO update(Long id, ReservationRequestDTO dto) {
        Reservation reservation = charger(id);
        verifier(dto);
        reservationMapper.updateEntity(dto, reservation);
        affecterLiens(dto, reservation);
        return reservationMapper.toDto(reservationRepository.save(reservation));
    }

    @Override
    public void deleteById(Long id) {
        reservationRepository.delete(charger(id));
    }

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = charger(idReservation);
        Client client = clientRepository.findFirstByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun client nommé " + nom + " " + prenom));
        reservation.setClient(client);
        return reservationMapper.toDto(reservation);
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        ReservationRequestDTO demande = new ReservationRequestDTO(requestDTO.dateDebut(), requestDTO.dateFin(),
                StatutReservation.CONFIRMEE, requestDTO.idClient(), requestDTO.idVehicule());
        verifier(demande);
        Reservation reservation = new Reservation();
        reservationMapper.updateEntity(demande, reservation);
        affecterLiens(demande, reservation);
        reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.dateSignature());
        contrat.setMontantTotal(requestDTO.montantTotal());
        contrat.setValide(true);
        contrat.setReservation(reservation);
        reservation.setContrat(contratRepository.save(contrat));
        return reservationMapper.toDto(reservation);
    }

    private void affecterLiens(ReservationRequestDTO dto, Reservation reservation) {
        if (dto.idClient() != null) {
            reservation.setClient(clientRepository.findById(dto.idClient())
                    .orElseThrow(() -> new ResourceNotFoundException("Client", dto.idClient())));
        }
        if (dto.idVehicule() != null) {
            reservation.setVehicule(vehiculeRepository.findById(dto.idVehicule())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.idVehicule())));
        }
    }

    private void verifier(ReservationRequestDTO dto) {
        if (dto.dateFin() != null && dto.dateFin().isBefore(dto.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findReservationsClientVehicule(Long idClient, Long idVehicule,
                                                                       LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas précéder la date de début");
        }
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, dateDebut, dateFin)
                .stream().map(reservationMapper::toDto).toList();
    }

    private Reservation charger(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
}
