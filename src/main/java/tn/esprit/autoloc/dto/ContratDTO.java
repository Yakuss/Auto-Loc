package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO simplifié pour les retours de services d'affectation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContratDTO {
    
    private Long idContrat;
    private LocalDate dateSignature;
    private BigDecimal montantTotal;
    private Boolean valide;
    
    // Info réservation associée
    private Long reservationId;
    private LocalDate reservationDateDebut;
    private LocalDate reservationDateFin;
}
