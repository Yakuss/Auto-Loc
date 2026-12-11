package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ContratResponseDTO;
import tn.esprit.autoloc.dto.mapper.ContratMapper;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public Contrat create(Contrat contrat) {
        // Validation: refuse un id non null
        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException("Un nouveau contrat ne doit pas avoir d'identifiant");
        }
        
        // Règle métier: refuser un montant total négatif
        if (contrat.getMontantTotal() != null && contrat.getMontantTotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant total ne peut pas être négatif");
        }
        
        return contratRepository.save(contrat);
    }

    @Override
    @Transactional(readOnly = true)
    public Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    public Contrat update(Long id, Contrat contrat) {
        // Charger l'existant
        Contrat existant = findById(id);
        
        // Recopier les attributs modifiables (sans toucher à l'id ni à la collection de paiements)
        if (contrat.getMontantTotal() != null) {
            if (contrat.getMontantTotal().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Le montant total ne peut pas être négatif");
            }
            existant.setMontantTotal(contrat.getMontantTotal());
        }
        if (contrat.getDateSignature() != null) {
            existant.setDateSignature(contrat.getDateSignature());
        }
        // Mise à jour du champ valide
        existant.setValide(contrat.getValide());
        
        return contratRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        // Vérifier l'existence avant suppression
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        
        // La suppression d'un contrat supprime ses paiements par cascade
        contratRepository.deleteById(id);
    }

    /**
     * Créer un contrat et l'affecter à une réservation identifiée par ses dates de début et fin
     */
    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        log.info("Création d'un contrat signé le {} pour la réservation du {} au {}", 
                dateSignature, dateDebut, dateFin);
        
        // 1. Rechercher la réservation par ses dates
        Reservation reservation = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Reservation introuvable avec dateDebut=%s et dateFin=%s", dateDebut, dateFin)));
        
        // 2. Vérifier qu'un contrat n'existe pas déjà pour cette réservation
        if (reservation.getContrat() != null) {
            throw new IllegalArgumentException(
                    "Un contrat existe déjà pour cette réservation (ID: " + reservation.getContrat().getIdContrat() + ")");
        }
        
        // 3. Calculer le montant total (nombre de jours * tarif journalier)
        BigDecimal montantTotal = BigDecimal.ZERO;
        if (reservation.getVehicule() != null && reservation.getVehicule().getTarifJournalier() != null) {
            long nombreJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
            if (nombreJours < 1) nombreJours = 1; // Minimum 1 jour
            montantTotal = reservation.getVehicule().getTarifJournalier()
                    .multiply(BigDecimal.valueOf(nombreJours));
        }
        
        // 4. Créer le contrat
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        
        // 5. Lier la réservation au contrat
        reservation.setContrat(contrat);
        
        // 6. Sauvegarder le contrat
        Contrat savedContrat = contratRepository.save(contrat);
        
        log.info("Contrat créé (ID: {}) et affecté à la réservation {} (montant: {})", 
                savedContrat.getIdContrat(), reservation.getIdReservation(), montantTotal);
        
        // 7. Convertir en DTO et retourner
        return mapToContratDTO(savedContrat);
    }

    /**
     * Méthode utilitaire pour convertir Contrat en ContratDTO
     */
    private ContratDTO mapToContratDTO(Contrat contrat) {
        ContratDTO.ContratDTOBuilder builder = ContratDTO.builder()
                .idContrat(contrat.getIdContrat())
                .dateSignature(contrat.getDateSignature())
                .montantTotal(contrat.getMontantTotal())
                .valide(contrat.getValide());
        
        // Ajouter info réservation si présente
        if (contrat.getReservation() != null) {
            builder.reservationId(contrat.getReservation().getIdReservation())
                   .reservationDateDebut(contrat.getReservation().getDateDebut())
                   .reservationDateFin(contrat.getReservation().getDateFin());
        }
        
        return builder.build();
    }
    
    // ========== Atelier 9 - Keyword Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> getContratsParClient(String nom, String prenom) {
        log.info("Recherche des contrats pour le client {} {}", nom, prenom);
        
        List<Contrat> contrats = contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom);
        
        log.info("Trouvé {} contrat(s) pour {} {}", contrats.size(), nom, prenom);
        
        return contrats.stream()
                .map(contratMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    // ========== Atelier 9 - JPQL Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<ContratResponseDTO> getContratsArrivantAEcheanceSousNHeures(int heures) {
        log.info("Recherche des contrats arrivant à échéance sous {} heures", heures);
        
        List<Contrat> contrats = contratRepository.findContratsArrivantAEcheanceSousNHeures(heures);
        
        log.info("Trouvé {} contrat(s) arrivant à échéance sous {} heures", contrats.size(), heures);
        
        return contrats.stream()
                .map(contratMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
