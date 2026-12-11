package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour représenter un client dans le top 5 par nombre de réservations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Top5ClientDTO {
    
    private Long idClient;
    private String nom;
    private String prenom;
    private String email;
    private Long nombreReservations;
}
