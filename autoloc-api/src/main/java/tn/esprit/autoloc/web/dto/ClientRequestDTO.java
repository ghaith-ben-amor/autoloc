package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

public record ClientRequestDTO(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank @Email String email,
        @Pattern(regexp = "\\+?[0-9 ]{8,15}", message = "numéro de téléphone invalide") String telephone,
        @NotBlank String numPermis,
        @PastOrPresent LocalDate dateInscription) {
}
