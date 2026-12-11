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
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.dto.mapper.VehiculeMapper;
import tn.esprit.autoloc.service.IVehiculeService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    @PostMapping
    @Operation(summary = "Créer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<VehiculeResponseDTO> createVehicule(@Valid @RequestBody VehiculeRequestDTO requestDTO) {
        Vehicule vehicule = vehiculeMapper.toEntity(requestDTO);
        Vehicule created = vehiculeService.create(vehicule);
        VehiculeResponseDTO responseDTO = vehiculeMapper.toResponseDTO(created);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un véhicule par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public ResponseEntity<VehiculeResponseDTO> getVehiculeById(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        Vehicule vehicule = vehiculeService.findById(id);
        VehiculeResponseDTO responseDTO = vehiculeMapper.toResponseDTO(vehicule);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping
    @Operation(summary = "Lister tous les véhicules")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée avec succès")
    })
    public ResponseEntity<List<VehiculeResponseDTO>> getAllVehicules() {
        List<Vehicule> vehicules = vehiculeService.findAll();
        List<VehiculeResponseDTO> responseDTOs = vehicules.stream()
                .map(vehiculeMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    public ResponseEntity<VehiculeResponseDTO> updateVehicule(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
            @Valid @RequestBody VehiculeRequestDTO requestDTO) {
        Vehicule updated = vehiculeService.update(id, vehiculeMapper.toEntity(requestDTO));
        VehiculeResponseDTO responseDTO = vehiculeMapper.toResponseDTO(updated);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    public ResponseEntity<Void> deleteVehicule(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Endpoints métier d'affectation ==========

    @PutMapping("/{idVehicule}/affecter-equipement/{idEquipement}")
    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule avec succès"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    public ResponseEntity<VehiculeDTO> affecterVehiculeAEquipement(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        VehiculeDTO responseDTO = vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
        return ResponseEntity.ok(responseDTO);
    }
    
    // ========== Atelier 9 - JPQL Query Endpoint ==========

    @GetMapping("/disponibles")
    @Operation(summary = "JPQL QUERY 1: Véhicules disponibles pour ville, catégorie et période")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles")
    })
    public ResponseEntity<List<VehiculeResponseDTO>> getVehiculesDisponibles(
            @Parameter(description = "Ville") @RequestParam String ville,
            @Parameter(description = "Catégorie") @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Date début (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date fin (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        List<VehiculeResponseDTO> vehicules = vehiculeService
                .getVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
        return ResponseEntity.ok(vehicules);
    }
}
