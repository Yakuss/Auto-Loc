package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    
    /**
     * Recherche une réservation par ses dates de début et fin
     * @param dateDebut Date de début de la réservation
     * @param dateFin Date de fin de la réservation
     * @return Optional contenant la réservation si elle existe
     */
    @Query("SELECT r FROM Reservation r WHERE r.dateDebut = :dateDebut AND r.dateFin = :dateFin")
    Optional<Reservation> findByDateDebutAndDateFin(@Param("dateDebut") LocalDate dateDebut, 
                                                      @Param("dateFin") LocalDate dateFin);
    
    // ========== KEYWORD QUERIES ==========
    
    /**
     * KEYWORD QUERY 2: Liste des réservations d'un client pour un véhicule donné
     * dont la date fin est entre deux dates, ordonné par date fin décroissant
     */
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId, 
            Long vehiculeId, 
            LocalDate dateDebut, 
            LocalDate dateFin
    );
}
