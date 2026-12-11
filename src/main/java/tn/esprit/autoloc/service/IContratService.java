package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.dto.ContratResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    Contrat create(Contrat contrat);
    Contrat findById(Long id);
    List<Contrat> findAll();
    Contrat update(Long id, Contrat contrat);
    void deleteById(Long id);
    
    // Méthodes métier d'affectation
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
    
    // ========== Atelier 9 - Keyword Queries ==========
    List<ContratResponseDTO> getContratsParClient(String nom, String prenom);
    
    // ========== Atelier 9 - JPQL Queries ==========
    List<ContratResponseDTO> getContratsArrivantAEcheanceSousNHeures(int heures);
}
