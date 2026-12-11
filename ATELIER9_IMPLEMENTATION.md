# 📚 Atelier 9 - Keyword & JPQL Implementation

## ✅ Progress Tracker

### Keyword Queries
- [x] **KW1**: Contrats par client (nom, prénom) - `IContratRepository`
- [x] **KW2**: Réservations client + véhicule entre dates - `IReservationRepository`
- [x] **KW3**: Agences avec contrats > montant - `IAgenceRepository`

### JPQL Queries
- [x] **JPQL1**: Véhicules disponibles (ville, catégorie, période) - `IVehiculeRepository`
- [x] **JPQL2**: Chiffre d'affaires par agence - `IAgenceRepository`
- [x] **JPQL3**: Contrats échéance < N heures - `IContratRepository`
- [x] **JPQL4**: Top 5 clients par nombre réservations - `IClientRepository`

### Service Layer
- [x] ContratService - getContratsParClient, getContratsArrivantAEcheanceSousNHeures
- [ ] ReservationService - getReservationsClientVehiculeEntreDates
- [ ] AgenceService - getAgencesAvecContratsMontantSuperieur, getChiffreAffairesParAgence
- [ ] VehiculeService - getVehiculesDisponibles
- [ ] ClientService - getTop5ClientsParNombreReservations

### Controller Layer
- [ ] ContratController - 2 endpoints
- [ ] ReservationController - 1 endpoint
- [ ] AgenceController - 2 endpoints
- [ ] VehiculeController - 1 endpoint
- [ ] ClientController - 1 endpoint

---

## 📋 Repositories Summary

### IContratRepository
```java
// Keyword Query 1
List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

// JPQL Query 3
@Query("SELECT c FROM Contrat c WHERE c.valide = true ...")
List<Contrat> findContratsArrivantAEcheanceSousNHeures(@Param("heures") int heures);
```

### IReservationRepository
```java
// Keyword Query 2
List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
    Long clientId, Long vehiculeId, LocalDate dateDebut, LocalDate dateFin);
```

### IAgenceRepository
```java
// Keyword Query 3 (using @Query for complex navigation)
@Query("SELECT DISTINCT a FROM Agence a JOIN a.vehicules v JOIN v.reservations r JOIN r.contrat c WHERE c.montantTotal > :montant")
List<Agence> findAgencesWithContratsMontantSuperieurA(@Param("montant") BigDecimal montant);

// JPQL Query 2
@Query("SELECT a, SUM(c.montantTotal) FROM Agence a JOIN a.vehicules v JOIN v.reservations r JOIN r.contrat c WHERE c.valide = true GROUP BY a ORDER BY SUM(c.montantTotal) DESC")
List<Object[]> calculerChiffreAffairesParAgence();
```

### IVehiculeRepository
```java
// JPQL Query 1
@Query("SELECT v FROM Vehicule v WHERE v.agence.ville = :ville AND v.categorie = :categorie ...")
List<Vehicule> findVehiculesDisponiblesPourVilleCategorieEtPeriode(...);
```

### IClientRepository
```java
// JPQL Query 4
@Query("SELECT c, COUNT(r) FROM Client c LEFT JOIN c.reservations r GROUP BY c ORDER BY COUNT(r) DESC")
List<Object[]> findTop5ClientsByNombreReservations();
```

---

## 🎯 REST Endpoints to Implement

### Contrat Controller
1. `GET /api/contrats/client?nom={nom}&prenom={prenom}` - Liste contrats par client
2. `GET /api/contrats/echeance?heures={heures}` - Contrats arrivant à échéance

### Reservation Controller  
3. `GET /api/reservations/client-vehicule?clientId={id}&vehiculeId={id}&dateDebut={date}&dateFin={date}` - Réservations filtrées

### Agence Controller
4. `GET /api/agences/contrats-montant?montant={montant}` - Agences avec contrats > montant
5. `GET /api/agences/chiffre-affaires` - Chiffre d'affaires par agence

### Vehicule Controller
6. `GET /api/vehicules/disponibles?ville={ville}&categorie={cat}&dateDebut={date}&dateFin={date}` - Véhicules disponibles

### Client Controller
7. `GET /api/clients/top5` - Top 5 clients

---

## 📝 DTOs Created
- ✅ Top5ClientDTO
- ✅ ChiffreAffairesAgenceDTO

