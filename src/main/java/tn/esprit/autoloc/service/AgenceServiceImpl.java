package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceResponseDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.dto.mapper.AgenceMapper;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public Agence create(Agence agence) {
        // Validation: refuse un id non null
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException("Une nouvelle agence ne doit pas avoir d'identifiant");
        }
        
        // Règle métier: refuser si un attribut obligatoire est vide
        if (agence.getNom() == null || agence.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'agence ne peut pas être vide");
        }
        
        return agenceRepository.save(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public Agence findById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        Agence existant = findById(id);
        
        if (agence.getNom() != null && !agence.getNom().trim().isEmpty()) {
            existant.setNom(agence.getNom());
        }
        if (agence.getVille() != null) {
            existant.setVille(agence.getVille());
        }
        if (agence.getAdresse() != null) {
            existant.setAdresse(agence.getAdresse());
        }
        if (agence.getTelephone() != null) {
            existant.setTelephone(agence.getTelephone());
        }
        
        return agenceRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }
    
    // ========== Atelier 9 - Keyword Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDTO> getAgencesAvecContratsMontantSuperieur(BigDecimal montant) {
        log.info("Recherche des agences avec contrats > {}", montant);
        
        List<Agence> agences = agenceRepository.findAgencesWithContratsMontantSuperieurA(montant);
        
        log.info("Trouvé {} agence(s)", agences.size());
        
        return agences.stream()
                .map(agenceMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    // ========== Atelier 9 - JPQL Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesAgenceDTO> getChiffreAffairesParAgence() {
        log.info("Calcul du chiffre d'affaires par agence");
        
        List<Object[]> results = agenceRepository.calculerChiffreAffairesParAgence();
        
        List<ChiffreAffairesAgenceDTO> dtos = results.stream()
                .map(result -> {
                    Agence agence = (Agence) result[0];
                    BigDecimal chiffreAffaires = (BigDecimal) result[1];
                    
                    return ChiffreAffairesAgenceDTO.builder()
                            .idAgence(agence.getIdAgence())
                            .nomAgence(agence.getNom())
                            .ville(agence.getVille())
                            .chiffreAffaires(chiffreAffaires != null ? chiffreAffaires : BigDecimal.ZERO)
                            .build();
                })
                .collect(Collectors.toList());
        
        log.info("Calculé le CA pour {} agence(s)", dtos.size());
        
        return dtos;
    }
}
