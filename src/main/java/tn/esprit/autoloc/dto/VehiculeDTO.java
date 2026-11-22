package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;

/**
 * DTO simplifié pour les retours de services d'affectation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDTO {
    
    private Long idVehicule;
    private String immatriculation;
    private String marque;
    private String modele;
    private CategorieVehicule categorie;
    private BigDecimal tarifJournalier;
    private StatutVehicule statut;
    
    // Information simplifiée sur l'agence
    private Long agenceId;
    private String agenceNom;
}
