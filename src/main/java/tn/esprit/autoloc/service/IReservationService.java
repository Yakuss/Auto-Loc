package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    Reservation create(Reservation reservation);
    Reservation findById(Long id);
    List<Reservation> findAll();
    Reservation update(Long id, Reservation reservation);
    void deleteById(Long id);
    
    // Méthodes métier d'affectation
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
    
    // ========== Atelier 9 - Keyword Queries ==========
    List<ReservationResponseDTO> getReservationsClientVehiculeEntreDates(
            Long clientId, 
            Long vehiculeId, 
            LocalDate dateDebut, 
            LocalDate dateFin
    );
}
