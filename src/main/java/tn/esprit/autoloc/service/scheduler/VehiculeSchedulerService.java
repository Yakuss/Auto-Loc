package tn.esprit.autoloc.service.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service planifié pour gérer automatiquement le statut des véhicules
 * et des réservations à la fin des locations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Remet le statut d'un véhicule à DISPONIBLE à la fin d'une location
     * et ferme le statut de réservation (TERMINEE)
     * 
     * Planifié chaque jour à 1h du matin
     * 
     * Cron expression: "0 0 1 * * *"
     * - 0: seconde 0
     * - 0: minute 0
     * - 1: heure 1 (1h du matin)
     * - *: tous les jours du mois
     * - *: tous les mois
     * - *: tous les jours de la semaine
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void mettreAJourStatutVehiculesEtReservations() {
        log.info("=== Début mise à jour des statuts véhicules et réservations ===");
        
        LocalDate aujourdhui = LocalDate.now();
        int vehiculesLiberes = 0;
        int reservationsTerminees = 0;
        
        try {
            // Récupérer toutes les réservations actives (confirmées ou en attente)
            List<Reservation> reservationsActives = reservationRepository.findAll().stream()
                    .filter(reservation -> 
                        reservation.getStatut() == StatutReservation.CONFIRMEE || 
                        reservation.getStatut() == StatutReservation.EN_ATTENTE)
                    .filter(reservation -> reservation.getDateFin() != null)
                    .filter(reservation -> reservation.getDateFin().isBefore(aujourdhui))
                    .collect(Collectors.toList());
            
            if (reservationsActives.isEmpty()) {
                log.info("Aucune réservation à terminer aujourd'hui");
            } else {
                log.info("📦 Traitement de {} réservation(s) arrivée(s) à échéance", reservationsActives.size());
                
                for (Reservation reservation : reservationsActives) {
                    try {
                        // 1. Fermer la réservation
                        log.info("   🔄 Fermeture réservation ID: {} (date fin: {})", 
                                reservation.getIdReservation(), 
                                reservation.getDateFin());
                        
                        reservation.setStatut(StatutReservation.TERMINEE);
                        reservationRepository.save(reservation);
                        reservationsTerminees++;
                        
                        // 2. Libérer le véhicule associé
                        if (reservation.getVehicule() != null) {
                            Vehicule vehicule = reservation.getVehicule();
                            
                            // Vérifier que le véhicule était en location et n'est pas en maintenance
                            if (vehicule.getStatut() == StatutVehicule.LOUE) {
                                log.info("   🚗 Libération véhicule {} (ID: {})", 
                                        vehicule.getImmatriculation(), 
                                        vehicule.getIdVehicule());
                                
                                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                                vehiculeRepository.save(vehicule);
                                vehiculesLiberes++;
                                
                                log.info("   ✅ Véhicule {} remis à DISPONIBLE", vehicule.getImmatriculation());
                            } else {
                                log.info("   ⚠️ Véhicule {} non libéré (statut actuel: {})", 
                                        vehicule.getImmatriculation(), 
                                        vehicule.getStatut());
                            }
                        } else {
                            log.warn("   ⚠️ Réservation {} sans véhicule associé", reservation.getIdReservation());
                        }
                        
                    } catch (Exception e) {
                        log.error("❌ Erreur lors du traitement de la réservation {}: {}", 
                                reservation.getIdReservation(), e.getMessage());
                    }
                }
                
                log.info("📊 Résumé de l'exécution:");
                log.info("   - Réservations terminées: {}", reservationsTerminees);
                log.info("   - Véhicules libérés: {}", vehiculesLiberes);
            }
            
        } catch (Exception e) {
            log.error("❌ Erreur globale lors de la mise à jour des statuts: {}", e.getMessage(), e);
        }
        
        log.info("=== Fin mise à jour des statuts véhicules et réservations ===");
    }
}
