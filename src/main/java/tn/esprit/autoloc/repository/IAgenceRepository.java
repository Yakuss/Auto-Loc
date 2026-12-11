package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    
    // ========== KEYWORD QUERIES ==========
    
    /**
     * KEYWORD QUERY 3: Liste des agences qui ont des véhicules avec des réservations 
     * ayant des contrats dont le montant total est supérieur à un montant donné
     * Navigation: agence -> vehicules -> reservations -> contrat -> montantTotal
     */
    @Query("SELECT DISTINCT a FROM Agence a " +
           "JOIN a.vehicules v " +
           "JOIN v.reservations r " +
           "JOIN r.contrat c " +
           "WHERE c.montantTotal > :montant")
    List<Agence> findAgencesWithContratsMontantSuperieurA(@Param("montant") BigDecimal montant);
    
    // ========== JPQL QUERIES ==========
    
    /**
     * JPQL QUERY 2: Le chiffre d'affaires (somme des montants de contrats) par agence
     * Retourne un tableau d'objets [Agence, BigDecimal]
     */
    @Query("SELECT a, SUM(c.montantTotal) " +
           "FROM Agence a " +
           "JOIN a.vehicules v " +
           "JOIN v.reservations r " +
           "JOIN r.contrat c " +
           "WHERE c.valide = true " +
           "GROUP BY a " +
           "ORDER BY SUM(c.montantTotal) DESC")
    List<Object[]> calculerChiffreAffairesParAgence();
}
