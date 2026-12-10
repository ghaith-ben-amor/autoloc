package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;

    /**
     * Du lundi au vendredi à 7h : identifie les contrats valides dont la location
     * se termine entre aujourd'hui et dans deux jours.
     */
    @Scheduled(cron = "${autoloc.cron.contrats-a-echeance:0 0 7 * * MON-FRI}")
    @Transactional(readOnly = true)
    public List<ContratDTO> identifierContratsAEcheance() {
        LocalDate aujourdhui = LocalDate.now();
        List<ContratDTO> contrats = contratRepository
                .findByValideTrueAndReservationStatutNotInAndReservationDateFinBetween(
                        List.of(StatutReservation.ANNULEE, StatutReservation.TERMINEE),
                        aujourdhui, aujourdhui.plusDays(2))
                .stream()
                .map(contratMapper::toDto)
                .toList();

        log.info("{} contrat(s) arrivant à échéance sous 48 heures", contrats.size());
        contrats.forEach(contrat -> log.info("Contrat {} (réservation {}) arrive à échéance",
                contrat.idContrat(), contrat.idReservation()));
        return contrats;
    }
}
