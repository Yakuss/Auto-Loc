package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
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
}
