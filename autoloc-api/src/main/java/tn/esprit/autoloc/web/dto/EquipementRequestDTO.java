package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;

public record EquipementRequestDTO(
        @NotBlank String libelle) {
}
