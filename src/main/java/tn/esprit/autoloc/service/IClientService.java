package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.Top5ClientDTO;

import java.util.List;

public interface IClientService {
    Client create(Client client);
    Client findById(Long id);
    List<Client> findAll();
    Client update(Long id, Client client);
    void deleteById(Long id);
    
    // ========== Atelier 9 - JPQL Queries ==========
    List<Top5ClientDTO> getTop5ClientsParNombreReservations();
}
