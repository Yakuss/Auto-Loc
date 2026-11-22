package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO pour créer une réservation avec son contrat associé
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {
    
    // Données de la réservation
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;
    
    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;
    
    @NotNull(message = "L'ID du client est obligatoire")
    private Long clientId;
    
    @NotNull(message = "L'ID du véhicule est obligatoire")
    private Long vehiculeId;
    
    // Données du contrat
    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;
    
    @NotNull(message = "Le montant total est obligatoire")
    private BigDecimal montantTotal;
    
    private Boolean valide = true;
}
