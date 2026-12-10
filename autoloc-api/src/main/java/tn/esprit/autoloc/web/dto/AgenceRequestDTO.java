package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AgenceRequestDTO(
        @NotBlank String nom,
        @NotBlank String ville,
        String adresse,
        @Pattern(regexp = "\\+?[0-9 ]{8,15}", message = "numéro de téléphone invalide") String telephone) {
}
