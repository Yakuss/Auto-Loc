package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.dto.VehiculeResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {
    Vehicule create(Vehicule vehicule);
    Vehicule findById(Long id);
    List<Vehicule> findAll();
    Vehicule update(Long id, Vehicule vehicule);
    void deleteById(Long id);
    
    // Méthodes métier d'affectation
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    
    // ========== Atelier 9 - JPQL Queries ==========
    List<VehiculeResponseDTO> getVehiculesDisponibles(
            String ville, 
            CategorieVehicule categorie, 
            LocalDate dateDebut, 
            LocalDate dateFin
    );
}
