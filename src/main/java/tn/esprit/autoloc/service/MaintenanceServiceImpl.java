package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Maintenance create(Maintenance maintenance) {
        // Validation: refuse un id non null
        if (maintenance.getIdMaintenance() != null) {
            throw new IllegalArgumentException("Une nouvelle maintenance ne doit pas avoir d'identifiant");
        }
        
        // Règle métier: refuser une date de fin antérieure à la date de début
        if (maintenance.getDateDebut() != null && maintenance.getDateFin() != null) {
            if (maintenance.getDateFin().isBefore(maintenance.getDateDebut())) {
                throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
            }
        }
        
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional(readOnly = true)
    public Maintenance findById(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Maintenance> findAll() {
        return maintenanceRepository.findAll();
    }

    @Override
    public Maintenance update(Long id, Maintenance maintenance) {
        Maintenance existant = findById(id);
        
        if (maintenance.getDateDebut() != null) {
            existant.setDateDebut(maintenance.getDateDebut());
        }
        if (maintenance.getDateFin() != null) {
            existant.setDateFin(maintenance.getDateFin());
        }
        
        // Vérifier la cohérence des dates
        if (existant.getDateDebut() != null && existant.getDateFin() != null) {
            if (existant.getDateFin().isBefore(existant.getDateDebut())) {
                throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
            }
        }
        
        if (maintenance.getDescription() != null) {
            existant.setDescription(maintenance.getDescription());
        }
        
        return maintenanceRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance", id);
        }
        maintenanceRepository.deleteById(id);
    }

    /**
     * Créer une maintenance avec description et l'affecter à un véhicule identifié par son immatriculation
     */
    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        log.info("Création d'une maintenance '{}' pour le véhicule {}", description, immatriculation);
        
        // 1. Rechercher le véhicule par immatriculation
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'immatriculation: " + immatriculation));
        
        // 2. Créer la maintenance
        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        
        // 3. Sauvegarder la maintenance
        Maintenance savedMaintenance = maintenanceRepository.save(maintenance);
        
        log.info("Maintenance créée (ID: {}) et affectée au véhicule {} (ID: {})", 
                savedMaintenance.getIdMaintenance(), immatriculation, vehicule.getIdVehicule());
        
        // 4. Convertir en DTO et retourner
        return mapToVehiculeDTO(vehicule);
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
}
