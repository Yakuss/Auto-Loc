package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.dto.mapper.ReservationMapper;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public Reservation create(Reservation reservation) {
        // Validation: refuse un id non null
        if (reservation.getIdReservation() != null) {
            throw new IllegalArgumentException("Une nouvelle réservation ne doit pas avoir d'identifiant");
        }
        
        // Règle métier: refuser une date de fin antérieure à la date de début
        if (reservation.getDateDebut() != null && reservation.getDateFin() != null) {
            if (reservation.getDateFin().isBefore(reservation.getDateDebut())) {
                throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
            }
        }
        
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation update(Long id, Reservation reservation) {
        Reservation existant = findById(id);
        
        if (reservation.getDateDebut() != null) {
            existant.setDateDebut(reservation.getDateDebut());
        }
        if (reservation.getDateFin() != null) {
            existant.setDateFin(reservation.getDateFin());
        }
        
        // Vérifier la cohérence des dates après mise à jour
        if (existant.getDateDebut() != null && existant.getDateFin() != null) {
            if (existant.getDateFin().isBefore(existant.getDateDebut())) {
                throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
            }
        }
        
        if (reservation.getStatut() != null) {
            existant.setStatut(reservation.getStatut());
        }
        
        return reservationRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    /**
     * Affecter une réservation à un client identifié par nom et prénom
     */
    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        log.info("Affectation de la réservation {} au client {} {}", idReservation, nom, prenom);
        
        // 1. Récupérer la réservation
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable avec l'ID: " + idReservation));
        
        // 2. Rechercher le client par nom et prénom
        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Client introuvable avec le nom '%s' et le prénom '%s'", nom, prenom)));
        
        // 3. Affecter le client à la réservation
        reservation.setClient(client);
        
        // 4. Sauvegarder la réservation
        Reservation savedReservation = reservationRepository.save(reservation);
        
        log.info("Réservation {} affectée au client {} {} (ID: {})", 
                idReservation, nom, prenom, client.getIdClient());
        
        // 5. Retourner le DTO
        return reservationMapper.toResponseDTO(savedReservation);
    }

    /**
     * Créer une réservation et son contrat associé en une seule transaction
     */
    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        log.info("Création d'une réservation avec contrat associé");
        
        // 1. Valider les dates
        if (requestDTO.getDateFin().isBefore(requestDTO.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        
        // 2. Récupérer le client
        Client client = clientRepository.findById(requestDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'ID: " + requestDTO.getClientId()));
        
        // 3. Récupérer le véhicule
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable avec l'ID: " + requestDTO.getVehiculeId()));
        
        // 4. Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        
        // 5. Créer le contrat associé
        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature());
        contrat.setMontantTotal(requestDTO.getMontantTotal());
        contrat.setValide(requestDTO.getValide());
        
        // 6. Lier réservation et contrat (cascade gérée par @OneToOne)
        reservation.setContrat(contrat);
        contrat.setReservation(reservation);
        
        // 7. Sauvegarder (le contrat sera sauvegardé en cascade)
        Reservation savedReservation = reservationRepository.save(reservation);
        
        log.info("Réservation créée avec succès (ID: {}) avec contrat associé (ID: {})", 
                savedReservation.getIdReservation(), savedReservation.getContrat().getIdContrat());
        
        // 8. Retourner le DTO
        return reservationMapper.toResponseDTO(savedReservation);
    }
    
    // ========== Atelier 9 - Keyword Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> getReservationsClientVehiculeEntreDates(
            Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin) {
        log.info("Recherche réservations pour client {} et véhicule {} entre {} et {}", 
                clientId, vehiculeId, dateDebut, dateFin);
        
        List<Reservation> reservations = reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        clientId, vehiculeId, dateDebut, dateFin);
        
        log.info("Trouvé {} réservation(s)", reservations.size());
        
        return reservations.stream()
                .map(reservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
