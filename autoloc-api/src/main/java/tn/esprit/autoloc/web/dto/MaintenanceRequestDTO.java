package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record MaintenanceRequestDTO(
        @NotNull LocalDate dateDebut,
        LocalDate dateFin,
        @NotBlank String description,
        @NotNull Long idVehicule) {
}
