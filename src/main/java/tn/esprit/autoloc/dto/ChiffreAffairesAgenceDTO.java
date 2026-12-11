package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO pour représenter le chiffre d'affaires d'une agence
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesAgenceDTO {
    
    private Long idAgence;
    private String nomAgence;
    private String ville;
    private BigDecimal chiffreAffaires;
}
