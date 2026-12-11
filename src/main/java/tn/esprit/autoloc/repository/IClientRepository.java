package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {
    
    /**
     * Recherche un client par son nom et prénom
     * @param nom Le nom du client
     * @param prenom Le prénom du client
     * @return Optional contenant le client s'il existe
     */
    Optional<Client> findByNomAndPrenom(String nom, String prenom);
    
    // ========== JPQL QUERIES ==========
    
    /**
     * JPQL QUERY 4: Le top 5 des clients par nombre de réservations
     * Retourne un tableau d'objets [Client, Long(nombre de réservations)]
     */
    @Query("SELECT c, COUNT(r) " +
           "FROM Client c " +
           "LEFT JOIN c.reservations r " +
           "GROUP BY c " +
           "ORDER BY COUNT(r) DESC")
    List<Object[]> findTop5ClientsByNombreReservations();
}
