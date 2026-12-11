package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceResponseDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {
    Agence create(Agence agence);
    Agence findById(Long id);
    List<Agence> findAll();
    Agence update(Long id, Agence agence);
    void deleteById(Long id);
    
    // ========== Atelier 9 - Keyword Queries ==========
    List<AgenceResponseDTO> getAgencesAvecContratsMontantSuperieur(BigDecimal montant);
    
    // ========== Atelier 9 - JPQL Queries ==========
    List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence();
}
