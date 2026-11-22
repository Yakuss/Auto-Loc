# 📋 Services d'Affectation - Résumé Complet

## ✅ Objectif

Implémenter 5 services métier d'affectation avec retours en DTOs et exposition via REST API.

---

## 🎯 Services Implémentés

### 1️⃣ `affecterReservationAClient`

**Signature:** `ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom)`

**Localisation:**
- **Service:** `ReservationServiceImpl`
- **Interface:** `IReservationService`
- **Controller:** `ReservationController`

**Endpoint REST:**
```http
PUT /api/reservations/{idReservation}/affecter-client?nom={nom}&prenom={prenom}
```

**Logique métier:**
1. Récupère la réservation par ID
2. Recherche le client par nom ET prénom (méthode repository custom)
3. Affecte le client à la réservation
4. Sauvegarde et retourne le DTO

**Exemple d'utilisation:**
```bash
curl -X PUT "http://localhost:8081/api/reservations/1/affecter-client?nom=Dupont&prenom=Jean"
```

---

### 2️⃣ `affecterVehiculeAEquipement`

**Signature:** `VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement)`

**Localisation:**
- **Service:** `VehiculeServiceImpl`
- **Interface:** `IVehiculeService`
- **Controller:** `VehiculeController`

**Endpoint REST:**
```http
PUT /api/vehicules/{idVehicule}/affecter-equipement/{idEquipement}
```

**Logique métier:**
1. Récupère le véhicule par ID
2. Récupère l'équipement par ID
3. Ajoute l'équipement à la collection du véhicule (relation ManyToMany)
4. Sauvegarde et retourne le VehiculeDTO

**Exemple d'utilisation:**
```bash
curl -X PUT "http://localhost:8081/api/vehicules/1/affecter-equipement/2"
```

---

### 3️⃣ `affecterMaintenanceAvehicule`

**Signature:** `VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation)`

**Localisation:**
- **Service:** `MaintenanceServiceImpl`
- **Interface:** `IMaintenanceService`
- **Controller:** `MaintenanceController`

**Endpoint REST:**
```http
POST /api/maintenances/affecter?description={description}&immatriculation={immatriculation}
```

**Logique métier:**
1. Recherche le véhicule par immatriculation (méthode repository custom)
2. Crée une nouvelle maintenance avec la description fournie
3. Définit la date de début à aujourd'hui
4. Affecte le véhicule à la maintenance
5. Sauvegarde et retourne le VehiculeDTO

**Exemple d'utilisation:**
```bash
curl -X POST "http://localhost:8081/api/maintenances/affecter?description=Vidange&immatriculation=TUN-1234"
```

---

### 4️⃣ `affecterContratAReservation`

**Signature:** `ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin)`

**Localisation:**
- **Service:** `ContratServiceImpl`
- **Interface:** `IContratService`
- **Controller:** `ContratController`

**Endpoint REST:**
```http
POST /api/contrats/affecter-reservation?dateSignature={dateSignature}&dateDebut={dateDebut}&dateFin={dateFin}
```

**Logique métier:**
1. Recherche la réservation par ses dates de début et fin (méthode repository custom)
2. Vérifie qu'aucun contrat n'existe déjà pour cette réservation
3. Calcule le montant total (nombre de jours × tarif journalier)
4. Crée le contrat avec les données calculées
5. Lie le contrat à la réservation
6. Sauvegarde et retourne le ContratDTO

**Exemple d'utilisation:**
```bash
curl -X POST "http://localhost:8081/api/contrats/affecter-reservation?dateSignature=2026-11-22&dateDebut=2026-11-25&dateFin=2026-11-30"
```

---

### 5️⃣ `creerReservationEtContratAssocie`

**Signature:** `ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO)`

**Localisation:**
- **Service:** `ReservationServiceImpl`
- **Interface:** `IReservationService`
- **Controller:** `ReservationController`

**Endpoint REST:**
```http
POST /api/reservations/avec-contrat
```

**Logique métier:**
1. Valide les dates de réservation
2. Récupère le client par ID
3. Récupère le véhicule par ID
4. Crée la réservation avec statut EN_ATTENTE
5. Crée le contrat associé
6. Lie réservation et contrat (relation OneToOne)
7. Sauvegarde en cascade et retourne le DTO

**Exemple d'utilisation:**
```bash
curl -X POST "http://localhost:8081/api/reservations/avec-contrat" \
  -H "Content-Type: application/json" \
  -d '{
    "dateDebut": "2026-12-01",
    "dateFin": "2026-12-05",
    "clientId": 1,
    "vehiculeId": 2,
    "dateSignature": "2026-11-22",
    "montantTotal": 500.00,
    "valide": true
  }'
```

---

## 📦 DTOs Créés

### `VehiculeDTO`
```java
@Data
@Builder
public class VehiculeDTO {
    private Long idVehicule;
    private String immatriculation;
    private String marque;
    private String modele;
    private CategorieVehicule categorie;
    private BigDecimal tarifJournalier;
    private StatutVehicule statut;
    private Long agenceId;
    private String agenceNom;
}
```

### `ContratDTO`
```java
@Data
@Builder
public class ContratDTO {
    private Long idContrat;
    private LocalDate dateSignature;
    private BigDecimal montantTotal;
    private Boolean valide;
    private Long reservationId;
    private LocalDate reservationDateDebut;
    private LocalDate reservationDateFin;
}
```

### `ReservationWithContratRequestDTO`
```java
@Data
@Builder
public class ReservationWithContratRequestDTO {
    @NotNull private LocalDate dateDebut;
    @NotNull private LocalDate dateFin;
    @NotNull private Long clientId;
    @NotNull private Long vehiculeId;
    @NotNull private LocalDate dateSignature;
    @NotNull private BigDecimal montantTotal;
    private Boolean valide = true;
}
```

---

## 🔍 Méthodes Repository Custom Ajoutées

### `IClientRepository`
```java
Optional<Client> findByNomAndPrenom(String nom, String prenom);
```

### `IVehiculeRepository`
```java
Optional<Vehicule> findByImmatriculation(String immatriculation);
```

### `IReservationRepository`
```java
@Query("SELECT r FROM Reservation r WHERE r.dateDebut = :dateDebut AND r.dateFin = :dateFin")
Optional<Reservation> findByDateDebutAndDateFin(
    @Param("dateDebut") LocalDate dateDebut, 
    @Param("dateFin") LocalDate dateFin
);
```

---

## 📊 Architecture Respectée

### Principe: Séparation des responsabilités

```
┌─────────────────────────────────────┐
│         Controller Layer            │
│  - Exposition REST                  │
│  - Gestion HTTP (codes, headers)    │
│  - Documentation Swagger            │
│  - PAS DE LOGIQUE MÉTIER            │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│         Service Layer               │
│  - Logique métier                   │
│  - Validations                      │
│  - Calculs                          │
│  - Transactions                     │
│  - Mapping Entity ↔ DTO             │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│        Repository Layer             │
│  - Accès aux données                │
│  - Requêtes personnalisées          │
└─────────────────────────────────────┘
```

### ✅ Bonnes pratiques appliquées

1. **Controllers légers** : Aucune logique métier dans les contrôleurs
2. **Retours en DTO** : Jamais d'entités JPA exposées directement
3. **Services transactionnels** : Gestion automatique des transactions
4. **Logging** : Traces d'exécution avec Slf4j
5. **Gestion d'erreurs** : Exceptions métier appropriées
6. **Documentation** : Annotations Swagger sur tous les endpoints

---

## 🧪 Tests Recommandés

### Test 1: Affecter une réservation à un client

**Prérequis:**
1. Créer un client avec nom="Martin" et prenom="Sophie"
2. Créer une réservation

**Test:**
```bash
PUT /api/reservations/1/affecter-client?nom=Martin&prenom=Sophie
```

**Résultat attendu:** Status 200 + DTO avec clientNom="Martin" et clientPrenom="Sophie"

---

### Test 2: Affecter un équipement à un véhicule

**Prérequis:**
1. Créer un véhicule
2. Créer un équipement (GPS, Climatisation, etc.)

**Test:**
```bash
PUT /api/vehicules/1/affecter-equipement/1
```

**Résultat attendu:** Status 200 + VehiculeDTO

---

### Test 3: Créer maintenance et affecter à véhicule

**Prérequis:**
1. Créer un véhicule avec immatriculation="TUN-5678"

**Test:**
```bash
POST /api/maintenances/affecter?description=Révision&immatriculation=TUN-5678
```

**Résultat attendu:** Status 201 + VehiculeDTO

---

### Test 4: Créer contrat et affecter à réservation

**Prérequis:**
1. Créer une réservation du 2026-12-01 au 2026-12-05

**Test:**
```bash
POST /api/contrats/affecter-reservation?dateSignature=2026-11-22&dateDebut=2026-12-01&dateFin=2026-12-05
```

**Résultat attendu:** Status 201 + ContratDTO avec montantTotal calculé

---

### Test 5: Créer réservation avec contrat en une fois

**Test:**
```json
POST /api/reservations/avec-contrat
{
  "dateDebut": "2026-12-10",
  "dateFin": "2026-12-15",
  "clientId": 1,
  "vehiculeId": 2,
  "dateSignature": "2026-11-22",
  "montantTotal": 750.00,
  "valide": true
}
```

**Résultat attendu:** Status 201 + ReservationResponseDTO

---

## 📋 Checklist de Vérification

- [x] 3 DTOs créés (VehiculeDTO, ContratDTO, ReservationWithContratRequestDTO)
- [x] 3 méthodes repository custom ajoutées
- [x] 5 services métier implémentés avec logique complète
- [x] 5 endpoints REST créés dans les bons contrôleurs
- [x] Documentation Swagger sur tous les endpoints
- [x] Aucune logique métier dans les contrôleurs
- [x] Tous les retours sont des DTOs
- [x] Gestion des transactions (@Transactional)
- [x] Logging des opérations importantes
- [x] Gestion d'erreurs appropriée

---

## 🎓 Concepts Techniques Utilisés

### Spring Framework
- `@Transactional` : Gestion automatique des transactions
- `@Service` : Déclaration de beans de service
- `@RestController` : Contrôleurs REST
- `@RequestMapping`, `@PostMapping`, `@PutMapping` : Mapping HTTP

### Spring Data JPA
- Méthodes dérivées du nom : `findByNomAndPrenom`
- `@Query` : Requêtes JPQL personnalisées
- Relations JPA : `@OneToOne`, `@ManyToOne`, `@ManyToMany`
- Cascade automatique

### Validation
- `@Valid` : Validation automatique des DTOs
- `@NotNull` : Champs obligatoires

### Documentation
- `@Operation` : Description des endpoints
- `@Parameter` : Description des paramètres
- `@ApiResponses` : Codes de réponse possibles
- `@Tag` : Regroupement dans Swagger UI

### Patterns
- **DTO Pattern** : Découplage API/Domain
- **Service Layer Pattern** : Logique métier centralisée
- **Repository Pattern** : Abstraction de l'accès aux données

---

## 🚀 URLs Swagger

**Swagger UI:** http://localhost:8081/api/swagger-ui.html

**Sections concernées:**
- **Reservations** : 2 nouveaux endpoints métier
- **Vehicules** : 1 nouvel endpoint métier
- **Maintenances** : 1 nouvel endpoint métier
- **Contrats** : 1 nouvel endpoint métier

---

## 📝 Remarques Importantes

1. **Pas de logique dans les controllers** : Tous les contrôleurs respectent le principe de responsabilité unique en délégant toute la logique aux services.

2. **DTOs obligatoires** : Aucune entité JPA n'est exposée directement via l'API REST.

3. **Transactions** : Toutes les opérations d'écriture sont transactionnelles, garantissant l'intégrité des données.

4. **Calculs métier** : Le montant total du contrat est calculé automatiquement (nb jours × tarif).

5. **Validations** : Vérifications métier (dates cohérentes, existence des entités, unicité des contrats).

---

**Status** : ✅ Tous les services d'affectation implémentés et testables  
**Date** : Novembre 2026  
**Version Spring Boot** : 3.3.1  
**Version Java** : 17

