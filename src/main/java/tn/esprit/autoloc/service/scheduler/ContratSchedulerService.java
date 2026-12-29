package tn.esprit.autoloc.service.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service planifié pour gérer les contrats
 * Exécute des tâches automatiques selon un planning défini
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Identifie les contrats arrivant à échéance sous 48 heures
     * Planifié tous les jours de la semaine à 7h du matin
     * 
     * Cron expression: "0 0 7 * * MON-FRI"
     * - 0: seconde 0
     * - 0: minute 0
     * - 7: heure 7
     * - *: tous les jours du mois
     * - *: tous les mois
     * - MON-FRI: du lundi au vendredi
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void verifierContratsProchesEcheance() {
        log.info("=== Début vérification des contrats proches de l'échéance ===");
        
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dans48Heures = aujourdhui.plusDays(2);
        
        try {
            // Récupérer tous les contrats actifs
            List<Contrat> tousLesContrats = contratRepository.findAll();
            
            // Filtrer les contrats avec réservation se terminant dans les 48 heures
            List<Contrat> contratsProchesEcheance = tousLesContrats.stream()
                    .filter(contrat -> contrat.getValide() != null && contrat.getValide())
                    .filter(contrat -> contrat.getReservation() != null)
                    .filter(contrat -> contrat.getReservation().getDateFin() != null)
                    .filter(contrat -> {
                        LocalDate dateFin = contrat.getReservation().getDateFin();
                        return !dateFin.isBefore(aujourdhui) && !dateFin.isAfter(dans48Heures);
                    })
                    .collect(Collectors.toList());
            
            if (contratsProchesEcheance.isEmpty()) {
                log.info("Aucun contrat n'arrive à échéance dans les 48 heures");
            } else {
                log.info("🔔 {} contrat(s) arrive(nt) à échéance dans les 48 heures:", contratsProchesEcheance.size());
                
                for (Contrat contrat : contratsProchesEcheance) {
                    LocalDate dateFin = contrat.getReservation().getDateFin();
                    long joursRestants = ChronoUnit.DAYS.between(aujourdhui, dateFin);
                    
                    log.info("   📋 Contrat ID: {} | Échéance: {} | Jours restants: {} | Montant: {} | Véhicule: {}", 
                            contrat.getIdContrat(),
                            dateFin,
                            joursRestants,
                            contrat.getMontantTotal(),
                            contrat.getReservation().getVehicule() != null 
                                ? contrat.getReservation().getVehicule().getImmatriculation() 
                                : "N/A");
                }
                
               
            }
            
        } catch (Exception e) {
            log.error("❌ Erreur lors de la vérification des contrats proches de l'échéance: {}", e.getMessage(), e);
        }
        
        log.info("=== Fin vérification des contrats proches de l'échéance ===");
    }
}
