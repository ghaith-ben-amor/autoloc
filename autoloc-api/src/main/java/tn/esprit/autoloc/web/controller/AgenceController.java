package tn.esprit.autoloc.web.controller;

import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.RequestParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences")
public class AgenceController {

    private final IAgenceService agenceService;

    @GetMapping
    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée")
    public List<AgenceDTO> findAll() {
        return agenceService.findAll();
    }

    @GetMapping("/contrats-superieurs")
    @Operation(summary = "Agences ayant un contrat supérieur à un montant")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée")
    public List<AgenceDTO> findAgencesAvecContratSuperieurA(@RequestParam BigDecimal montant) {
        return agenceService.findAgencesAvecContratSuperieurA(montant);
    }

    @GetMapping("/chiffre-affaires")
    @Operation(summary = "Chiffre d'affaires par agence")
    @ApiResponse(responseCode = "200", description = "Liste renvoyée")
    public List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence() {
        return agenceService.calculerChiffreAffairesParAgence();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200", description = "Ressource trouvée")
    @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    public AgenceDTO findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une agence")
    @ApiResponse(responseCode = "201", description = "Création réussie")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    public AgenceDTO create(@Valid @RequestBody AgenceRequestDTO dto) {
        return agenceService.create(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Modification réussie")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    public AgenceDTO update(@PathVariable Long id, @Valid @RequestBody AgenceRequestDTO dto) {
        return agenceService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Suppression réussie")
    @ApiResponse(responseCode = "404", description = "Ressource introuvable")
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }
}
