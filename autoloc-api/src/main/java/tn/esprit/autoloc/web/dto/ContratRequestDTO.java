package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ContratRequestDTO(
        @NotNull LocalDate dateSignature,
        @NotNull @PositiveOrZero BigDecimal montantTotal,
        boolean valide,
        Long idReservation,
        List<@Valid PaiementRequestDTO> paiements) {
}
