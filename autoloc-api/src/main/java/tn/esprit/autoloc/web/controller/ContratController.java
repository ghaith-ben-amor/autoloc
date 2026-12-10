package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats")
public class ContratController {

    private final IContratService contratService;

    @GetMapping
    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée")
    public List<ContratDTO> findAll() {
        return contratService.findAll();
    }

    @GetMapping("/client")
    @Operation(summary = "Contrats d'un client (nom et prénom)")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée")
    public List<ContratDTO> findContratsDuClient(@RequestParam String nom,
                                                 @RequestParam String prenom) {
        return contratService.findContratsDuClient(nom, prenom);
    }

    @GetMapping("/echeance")
    @Operation(summary = "Contrats arrivant à échéance sous N heures")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée")
    public List<ContratDTO> findContratsArrivantAEcheance(@RequestParam(defaultValue = "48") int heures) {
        return contratService.findContratsArrivantAEcheance(heures);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un contrat")
    @ApiResponse(responseCode = "200", description = "Ressource trouvée")
    @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    public ContratDTO findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un contrat")
    @ApiResponse(responseCode = "201", description = "Création réussie")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    public ContratDTO create(@Valid @RequestBody ContratRequestDTO dto) {
        return contratService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200", description = "Modification réussie")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    public ContratDTO update(@PathVariable Long id, @Valid @RequestBody ContratRequestDTO dto) {
        return contratService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(responseCode = "204", description = "Suppression réussie")
    @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }

    @PutMapping("/affecter-reservation")
    @Operation(summary = "Affecter un contrat à une réservation")
    @ApiResponse(responseCode = "200", description = "Affectation réussie")
    @ApiResponse(responseCode = "404", description = "Contrat ou réservation introuvable")
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }
}
