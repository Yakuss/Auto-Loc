package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.dto.mapper.VehiculeMapper;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public Vehicule create(Vehicule vehicule) {
        // Validation: refuse un id non null
        if (vehicule.getIdVehicule() != null) {
            throw new IllegalArgumentException("Un nouveau véhicule ne doit pas avoir d'identifiant");
        }
        
        // Règle métier: refuser une valeur numérique négative
        if (vehicule.getTarifJournalier() != null && vehicule.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
        
        log.info("Création d'un nouveau véhicule : {}", vehicule.getImmatriculation());
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findById(Long id) {
        log.info("Recherche du véhicule avec ID : {}", id);
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAll() {
        log.info("Récupération de tous les véhicules");
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule vehicule) {
        log.info("Mise à jour du véhicule avec ID : {}", id);
        
        // Charger l'existant
        Vehicule existant = findById(id);
        
        // Recopier les attributs modifiables
        if (vehicule.getImmatriculation() != null) {
            existant.setImmatriculation(vehicule.getImmatriculation());
        }
        if (vehicule.getMarque() != null) {
            existant.setMarque(vehicule.getMarque());
        }
        if (vehicule.getModele() != null) {
            existant.setModele(vehicule.getModele());
        }
        if (vehicule.getCategorie() != null) {
            existant.setCategorie(vehicule.getCategorie());
        }
        if (vehicule.getTarifJournalier() != null) {
            // Validation
            if (vehicule.getTarifJournalier().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
            }
            existant.setTarifJournalier(vehicule.getTarifJournalier());
        }
        if (vehicule.getStatut() != null) {
            existant.setStatut(vehicule.getStatut());
        }
        
        return vehiculeRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        log.info("Suppression du véhicule avec ID : {}", id);
        
        // Vérifier l'existence avant suppression
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        
        vehiculeRepository.deleteById(id);
    }

    /**
     * Affecter un équipement à un véhicule (relation ManyToMany)
     */
    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        log.info("Affectation de l'équipement {} au véhicule {}", idEquipement, idVehicule);
        
        // 1. Récupérer le véhicule
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable avec l'ID: " + idVehicule));
        
        // 2. Récupérer l'équipement
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement introuvable avec l'ID: " + idEquipement));
        
        // 3. Ajouter l'équipement au véhicule (relation ManyToMany)
        vehicule.getEquipements().add(equipement);
        
        // 4. Sauvegarder le véhicule (cascade gérée automatiquement)
        Vehicule savedVehicule = vehiculeRepository.save(vehicule);
        
        log.info("Equipement {} ({}) affecté au véhicule {} ({})", 
                idEquipement, equipement.getLibelle(), idVehicule, vehicule.getImmatriculation());
        
        // 5. Convertir en DTO et retourner
        return mapToVehiculeDTO(savedVehicule);
    }

    /**
     * Méthode utilitaire pour convertir Vehicule en VehiculeDTO
     */
    private VehiculeDTO mapToVehiculeDTO(Vehicule vehicule) {
        VehiculeDTO.VehiculeDTOBuilder builder = VehiculeDTO.builder()
                .idVehicule(vehicule.getIdVehicule())
                .immatriculation(vehicule.getImmatriculation())
                .marque(vehicule.getMarque())
                .modele(vehicule.getModele())
                .categorie(vehicule.getCategorie())
                .tarifJournalier(vehicule.getTarifJournalier())
                .statut(vehicule.getStatut());
        
        // Ajouter info agence si présente
        if (vehicule.getAgence() != null) {
            builder.agenceId(vehicule.getAgence().getIdAgence())
                   .agenceNom(vehicule.getAgence().getNom());
        }
        
        return builder.build();
    }
    
    // ========== Atelier 9 - JPQL Queries Implementation ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResponseDTO> getVehiculesDisponibles(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin) {
        log.info("Recherche véhicules disponibles: ville={}, catégorie={}, période={} à {}", 
                ville, categorie, dateDebut, dateFin);
        
        List<Vehicule> vehicules = vehiculeRepository
                .findVehiculesDisponiblesPourVilleCategorieEtPeriode(ville, categorie, dateDebut, dateFin);
        
        log.info("Trouvé {} véhicule(s) disponible(s)", vehicules.size());
        
        return vehicules.stream()
                .map(vehiculeMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
