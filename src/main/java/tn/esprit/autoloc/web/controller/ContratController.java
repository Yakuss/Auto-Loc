package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ContratRequestDTO;
import tn.esprit.autoloc.dto.ContratResponseDTO;
import tn.esprit.autoloc.dto.mapper.ContratMapper;
import tn.esprit.autoloc.service.IContratService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @PostMapping
    @Operation(summary = "Créer un contrat avec ses paiements (cascade)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<ContratResponseDTO> createContrat(@Valid @RequestBody ContratRequestDTO requestDTO) {
        Contrat contrat = contratMapper.toEntity(requestDTO);
        Contrat created = contratService.create(contrat);
        ContratResponseDTO responseDTO = contratMapper.toResponseDTO(created);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un contrat par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat trouvé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    public ResponseEntity<ContratResponseDTO> getContratById(
            @Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        Contrat contrat = contratService.findById(id);
        ContratResponseDTO responseDTO = contratMapper.toResponseDTO(contrat);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    @Operation(summary = "Lister tous les contrats")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès")
    })
    public ResponseEntity<List<ContratResponseDTO>> getAllContrats() {
        List<Contrat> contrats = contratService.findAll();
        List<ContratResponseDTO> responseDTOs = contrats.stream()
                .map(contratMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<ContratResponseDTO> updateContrat(
            @Parameter(description = "Identifiant du contrat") @PathVariable Long id,
            @Valid @RequestBody ContratRequestDTO requestDTO) {
        Contrat updated = contratService.update(id, contratMapper.toEntity(requestDTO));
        ContratResponseDTO responseDTO = contratMapper.toResponseDTO(updated);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un contrat (cascade supprime les paiements)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contrat supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    public ResponseEntity<Void> deleteContrat(
            @Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        contratService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Endpoints métier d'affectation ==========

    @PostMapping("/affecter-reservation")
    @Operation(summary = "Créer un contrat et l'affecter à une réservation par dates")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé et affecté à la réservation avec succès"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable avec ces dates"),
            @ApiResponse(responseCode = "400", description = "Un contrat existe déjà pour cette réservation")
    })
    public ResponseEntity<ContratDTO> affecterContratAReservation(
            @Parameter(description = "Date de signature du contrat") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @Parameter(description = "Date de début de la réservation") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la réservation") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        ContratDTO responseDTO = contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }
}
