// ===================================================================
// REMAINING SERVICE IMPLEMENTATIONS FOR ATELIER 9
// Copy these into the respective service files
// ===================================================================

// ===================================================================
// 1. VehiculeServiceImpl - Add at the end before closing brace
// ===================================================================
    // ========== Atelier 9 - JPQL Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> getVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        log.info("Recherche véhicules disponibles: ville={}, catégorie={}, période={} à {}", 
                ville, categorie, dateDebut, dateFin);
        
        List<Vehicule> vehicules = vehiculeRepository
                .findVehiculesDisponiblesPourVilleCategorieEtPeriode(ville, categorie, dateDebut, dateFin);
        
        log.info("Trouvé {} véhicule(s) disponible(s)", vehicules.size());
        
        return vehicules.stream()
                .map(vehiculeMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

// ===================================================================
// 2. ClientServiceImpl - Add at the end before closing brace
// ===================================================================
    // ========== Atelier 9 - JPQL Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<Top5ClientDTO> getTop5ClientsParNombreReservations() {
        log.info("Recherche du top 5 des clients par nombre de réservations");
        
        List<Object[]> results = clientRepository.findTop5ClientsByNombreReservations();
        
        // Limiter aux 5 premiers
        List<Top5ClientDTO> top5 = results.stream()
                .limit(5)
                .map(result -> {
                    Client client = (Client) result[0];
                    Long nombreReservations = (Long) result[1];
                    
                    return Top5ClientDTO.builder()
                            .idClient(client.getIdClient())
                            .nom(client.getNom())
                            .prenom(client.getPrenom())
                            .email(client.getEmail())
                            .nombreReservations(nombreReservations)
                            .build();
                })
                .collect(Collectors.toList());
        
        log.info("Top 5 clients calculé avec succès");
        
        return top5;
    }

// ===================================================================
// 3. ADD IMPORTS TO VehiculeServiceImpl
// ===================================================================
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.dto.mapper.VehiculeMapper;
import java.time.LocalDate;
import java.util.stream.Collectors;

// ===================================================================
// 4. ADD IMPORTS TO ClientServiceImpl  
// ===================================================================
import tn.esprit.autoloc.dto.Top5ClientDTO;
import java.util.stream.Collectors;

// ===================================================================
// 5. ADD FIELD TO VehiculeServiceImpl (after vehiculeRepository)
// ===================================================================
private final VehiculeMapper vehiculeMapper;

// ===================================================================
// 6. ADD FIELD TO ClientServiceImpl (if not already there)
// ===================================================================
// No additional fields needed, just imports

