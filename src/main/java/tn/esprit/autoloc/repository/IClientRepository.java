package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;

import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {
    
    /**
     * Recherche un client par son nom et prénom
     * @param nom Le nom du client
     * @param prenom Le prénom du client
     * @return Optional contenant le client s'il existe
     */
    Optional<Client> findByNomAndPrenom(String nom, String prenom);
}
