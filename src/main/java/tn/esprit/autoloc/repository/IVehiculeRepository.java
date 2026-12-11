package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    
    /**
     * Recherche un véhicule par son immatriculation
     * @param immatriculation L'immatriculation du véhicule
     * @return Optional contenant le véhicule s'il existe
     */
    Optional<Vehicule> findByImmatriculation(String immatriculation);
    
    // ========== JPQL QUERIES ==========
    
    /**
     * JPQL QUERY 1: Les véhicules disponibles pour une ville, une catégorie et une période données,
     * en excluant ceux ayant une réservation chevauchante
     */
    @Query("SELECT v FROM Vehicule v " +
           "WHERE v.agence.ville = :ville " +
           "AND v.categorie = :categorie " +
           "AND v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE " +
           "AND v.idVehicule NOT IN (" +
           "    SELECT r.vehicule.idVehicule FROM Reservation r " +
           "    WHERE (r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut) " +
           "    AND r.statut != tn.esprit.autoloc.domain.StatutReservation.ANNULEE" +
           ")")
    List<Vehicule> findVehiculesDisponiblesPourVilleCategorieEtPeriode(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin
    );
}
