package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    
    // ========== KEYWORD QUERIES ==========
    
    /**
     * KEYWORD QUERY 1: Récupérer la liste des contrats d'un client par nom et prénom
     * Utilise la navigation de propriétés: reservation.client.nom et reservation.client.prenom
     */
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);
    
    // ========== JPQL QUERIES ==========
    
    /**
     * JPQL QUERY 3: Les contrats arrivant à échéance sous N heures
     * Calcul basé sur la date de fin de la réservation associée
     */
    @Query("SELECT c FROM Contrat c " +
           "WHERE c.valide = true " +
           "AND c.reservation IS NOT NULL " +
           "AND c.reservation.dateFin IS NOT NULL " +
           "AND FUNCTION('TIMESTAMPDIFF', HOUR, CURRENT_TIMESTAMP, " +
           "    FUNCTION('TIMESTAMP', c.reservation.dateFin)) BETWEEN 0 AND :heures " +
           "ORDER BY c.reservation.dateFin ASC")
    List<Contrat> findContratsArrivantAEcheanceSousNHeures(@Param("heures") int heures);
}
