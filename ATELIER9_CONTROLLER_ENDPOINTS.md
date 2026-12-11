# 🌐 Atelier 9 - REST Controller Endpoints

## ✅ Implementation Status

### Services Layer
✅ **ALL IMPLEMENTED**
- ContratServiceImpl
- ReservationServiceImpl  
- AgenceServiceImpl
- VehiculeServiceImpl
- ClientServiceImpl

### Controllers Layer
Need to add endpoints to existing controllers

---

## 📋 Endpoints to Add

### 1. ContratController

Add these two endpoints:

```java
// ========== Atelier 9 - Keyword & JPQL Queries Endpoints ==========

@GetMapping("/client")
@Operation(summary = "KEYWORD QUERY 1: Contrats d'un client par nom et prénom")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée"),
        @ApiResponse(responseCode = "404", description = "Client introuvable")
})
public ResponseEntity<List<ContratResponseDTO>> getContratsParClient(
        @Parameter(description = "Nom du client") @RequestParam String nom,
        @Parameter(description = "Prénom du client") @RequestParam String prenom) {
    List<ContratResponseDTO> contrats = contratService.getContratsParClient(nom, prenom);
    return ResponseEntity.ok(contrats);
}

@GetMapping("/echeance")
@Operation(summary = "JPQL QUERY 3: Contrats arrivant à échéance sous N heures")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée")
})
public ResponseEntity<List<ContratResponseDTO>> getContratsArrivantAEcheance(
        @Parameter(description = "Nombre d'heures") @RequestParam(defaultValue = "48") int heures) {
    List<ContratResponseDTO> contrats = contratService.getContratsArrivantAEcheanceSousNHeures(heures);
    return ResponseEntity.ok(contrats);
}
```

**Test URLs:**
```
GET http://localhost:8081/api/contrats/client?nom=Dupont&prenom=Jean
GET http://localhost:8081/api/contrats/echeance?heures=48
```

---

### 2. ReservationController

Add this endpoint:

```java
// ========== Atelier 9 - Keyword Query Endpoint ==========

@GetMapping("/client-vehicule")
@Operation(summary = "KEYWORD QUERY 2: Réservations d'un client pour un véhicule entre deux dates")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée")
})
public ResponseEntity<List<ReservationResponseDTO>> getReservationsClientVehiculeEntreDates(
        @Parameter(description = "ID du client") @RequestParam Long clientId,
        @Parameter(description = "ID du véhicule") @RequestParam Long vehiculeId,
        @Parameter(description = "Date début (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @Parameter(description = "Date fin (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
    List<ReservationResponseDTO> reservations = reservationService
            .getReservationsClientVehiculeEntreDates(clientId, vehiculeId, dateDebut, dateFin);
    return ResponseEntity.ok(reservations);
}
```

**Add import:**
```java
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
```

**Test URL:**
```
GET http://localhost:8081/api/reservations/client-vehicule?clientId=1&vehiculeId=2&dateDebut=2026-01-01&dateFin=2026-12-31
```

---

### 3. AgenceController

Add these two endpoints:

```java
// ========== Atelier 9 - Keyword & JPQL Queries Endpoints ==========

@GetMapping("/contrats-montant")
@Operation(summary = "KEYWORD QUERY 3: Agences avec contrats supérieurs à un montant")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des agences récupérée")
})
public ResponseEntity<List<AgenceResponseDTO>> getAgencesAvecContratsMontantSuperieur(
        @Parameter(description = "Montant minimum") @RequestParam BigDecimal montant) {
    List<AgenceResponseDTO> agences = agenceService.getAgencesAvecContratsMontantSuperieur(montant);
    return ResponseEntity.ok(agences);
}

@GetMapping("/chiffre-affaires")
@Operation(summary = "JPQL QUERY 2: Chiffre d'affaires par agence")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Chiffre d'affaires calculé")
})
public ResponseEntity<List<ChiffreAffairesAgenceDTO>> getChiffreAffairesParAgence() {
    List<ChiffreAffairesAgenceDTO> chiffreAffaires = agenceService.getChiffreAffairesParAgence();
    return ResponseEntity.ok(chiffreAffaires);
}
```

**Add imports:**
```java
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;
import java.math.BigDecimal;
```

**Test URLs:**
```
GET http://localhost:8081/api/agences/contrats-montant?montant=500
GET http://localhost:8081/api/agences/chiffre-affaires
```

---

### 4. VehiculeController

Add this endpoint:

```java
// ========== Atelier 9 - JPQL Query Endpoint ==========

@GetMapping("/disponibles")
@Operation(summary = "JPQL QUERY 1: Véhicules disponibles pour ville, catégorie et période")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles")
})
public ResponseEntity<List<VehiculeResponseDTO>> getVehiculesDisponibles(
        @Parameter(description = "Ville") @RequestParam String ville,
        @Parameter(description = "Catégorie") @RequestParam CategorieVehicule categorie,
        @Parameter(description = "Date début (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @Parameter(description = "Date fin (YYYY-MM-DD)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
    List<VehiculeResponseDTO> vehicules = vehiculeService
            .getVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    return ResponseEntity.ok(vehicules);
}
```

**Add imports:**
```java
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.domain.CategorieVehicule;
import java.time.LocalDate;
```

**Test URL:**
```
GET http://localhost:8081/api/vehicules/disponibles?ville=Tunis&categorie=BERLINE&dateDebut=2026-12-15&dateFin=2026-12-20
```

---

### 5. ClientController

Add this endpoint:

```java
// ========== Atelier 9 - JPQL Query Endpoint ==========

@GetMapping("/top5")
@Operation(summary = "JPQL QUERY 4: Top 5 des clients par nombre de réservations")
@ApiResponses({
        @ApiResponse(responseCode = "200", description = "Top 5 calculé")
})
public ResponseEntity<List<Top5ClientDTO>> getTop5ClientsParNombreReservations() {
    List<Top5ClientDTO> top5 = clientService.getTop5ClientsParNombreReservations();
    return ResponseEntity.ok(top5);
}
```

**Add import:**
```java
import tn.esprit.autoloc.dto.Top5ClientDTO;
```

**Test URL:**
```
GET http://localhost:8081/api/clients/top5
```

---

## 🧪 Complete Test Scenarios

### Scenario 1: Keyword Queries

#### Test 1.1: Contrats par client
```bash
# Postman/Swagger
GET http://localhost:8081/api/contrats/client?nom=Dupont&prenom=Jean

# curl
curl -X GET "http://localhost:8081/api/contrats/client?nom=Dupont&prenom=Jean"
```

**Expected Response:**
```json
[
  {
    "idContrat": 1,
    "dateSignature": "2026-11-01",
    "montantTotal": 450.00,
    "valide": true,
    "reservationId": 5
  }
]
```

#### Test 1.2: Réservations client-véhicule
```bash
GET http://localhost:8081/api/reservations/client-vehicule?clientId=1&vehiculeId=2&dateDebut=2026-01-01&dateFin=2026-12-31
```

#### Test 1.3: Agences avec contrats > montant
```bash
GET http://localhost:8081/api/agences/contrats-montant?montant=500
```

---

### Scenario 2: JPQL Queries

#### Test 2.1: Véhicules disponibles
```bash
GET http://localhost:8081/api/vehicules/disponibles?ville=Tunis&categorie=BERLINE&dateDebut=2026-12-15&dateFin=2026-12-20
```

**Expected Response:**
```json
[
  {
    "idVehicule": 3,
    "immatriculation": "TUN-5678",
    "marque": "Peugeot",
    "modele": "308",
    "categorie": "BERLINE",
    "tarifJournalier": 120.00,
    "statut": "DISPONIBLE",
    "agenceId": 1,
    "agenceNom": "Agence Centre"
  }
]
```

#### Test 2.2: Chiffre d'affaires par agence
```bash
GET http://localhost:8081/api/agences/chiffre-affaires
```

**Expected Response:**
```json
[
  {
    "idAgence": 1,
    "nomAgence": "Agence Centre",
    "ville": "Tunis",
    "chiffreAffaires": 15000.00
  },
  {
    "idAgence": 2,
    "nomAgence": "Agence Nord",
    "ville": "Bizerte",
    "chiffreAffaires": 8500.00
  }
]
```

#### Test 2.3: Contrats à échéance
```bash
GET http://localhost:8081/api/contrats/echeance?heures=48
```

#### Test 2.4: Top 5 clients
```bash
GET http://localhost:8081/api/clients/top5
```

**Expected Response:**
```json
[
  {
    "idClient": 5,
    "nom": "Martin",
    "prenom": "Sophie",
    "email": "sophie.martin@example.com",
    "nombreReservations": 12
  },
  {
    "idClient": 2,
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "jean.dupont@example.com",
    "nombreReservations": 8
  }
]
```

---

## 📊 Swagger UI Testing

1. Start application: `.\mvnw.cmd spring-boot:run`
2. Open: http://localhost:8081/api/swagger-ui.html
3. Navigate to each controller section
4. Test each new endpoint with "Try it out"

---

## 🎯 Checklist

### Repositories
- [x] IContratRepository - Keyword & JPQL queries
- [x] IReservationRepository - Keyword query
- [x] IAgenceRepository - Keyword & JPQL queries
- [x] IVehiculeRepository - JPQL query
- [x] IClientRepository - JPQL query

### Services
- [x] ContratService - 2 methods
- [x] ReservationService - 1 method
- [x] AgenceService - 2 methods
- [x] VehiculeService - 1 method
- [x] ClientService - 1 method

### Controllers (TO ADD)
- [ ] ContratController - 2 endpoints
- [ ] ReservationController - 1 endpoint
- [ ] AgenceController - 2 endpoints
- [ ] VehiculeController - 1 endpoint
- [ ] ClientController - 1 endpoint

### DTOs
- [x] Top5ClientDTO
- [x] ChiffreAffairesAgenceDTO

---

## 📸 Screenshots to Capture

For each endpoint, capture:
1. **Swagger UI** - Request parameters filled
2. **Swagger UI** - Response body with data
3. **Postman** - Request setup
4. **Postman** - Response with 200 OK status

Example filenames:
- `keyword1_contrats_client_swagger.png`
- `keyword1_contrats_client_postman.png`
- `jpql1_vehicules_disponibles_swagger.png`
- `jpql4_top5_clients_response.png`

---

**Status**: Services ✅ | Controllers ⏳ | Tests ⏳

