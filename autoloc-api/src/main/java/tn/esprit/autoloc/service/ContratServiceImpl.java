package tn.esprit.autoloc.service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;
    private final PaiementMapper paiementMapper;

    @Override
    public ContratDTO create(ContratRequestDTO dto) {
        Contrat contrat = new Contrat();
        contratMapper.updateEntity(dto, contrat);
        if (dto.paiements() != null) {
            contrat.setPaiements(new ArrayList<>(dto.paiements().stream()
                    .map(paiement -> paiementMapper.toEntity(paiement, contrat))
                    .toList()));
        }
        affecterLiens(dto, contrat);
        return contratMapper.toDto(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {
        return contratMapper.toDto(charger(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toDto).toList();
    }

    @Override
    public ContratDTO update(Long id, ContratRequestDTO dto) {
        Contrat contrat = charger(id);
        contratMapper.updateEntity(dto, contrat);
        affecterLiens(dto, contrat);
        return contratMapper.toDto(contratRepository.save(contrat));
    }

    @Override
    public void deleteById(Long id) {
        contratRepository.delete(charger(id));
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        Contrat contrat = contratRepository.findFirstByDateSignatureAndReservationIsNull(dateSignature)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun contrat non affecté signé le " + dateSignature));
        Reservation reservation = reservationRepository
                .findFirstByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune réservation sans contrat du " + dateDebut + " au " + dateFin));
        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        return contratMapper.toDto(contrat);
    }

    private void affecterLiens(ContratRequestDTO dto, Contrat contrat) {
        if (dto.idReservation() != null) {
            contrat.setReservation(reservationRepository.findById(dto.idReservation())
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation", dto.idReservation())));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findContratsDuClient(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findContratsArrivantAEcheance(int heures) {
        if (heures < 0) {
            throw new IllegalArgumentException("Le nombre d'heures ne peut pas être négatif");
        }
        // La fin de location est une date : on retient le jour atteint dans N heures
        LocalDateTime maintenant = LocalDateTime.now();
        return contratRepository
                .findContratsArrivantAEcheance(maintenant.toLocalDate(), maintenant.plusHours(heures).toLocalDate())
                .stream().map(contratMapper::toDto).toList();
    }

    private Contrat charger(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }
}
