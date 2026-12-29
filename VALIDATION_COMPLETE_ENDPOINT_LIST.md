# 🎯 Guide Complet de Test - Tous les Endpoints AutoLoc

## 📋 Liste Complète des Endpoints pour Validation

**Base URL:** `http://localhost:8081/api`  
**Swagger UI:** `http://localhost:8081/api/swagger-ui.html`

---

## 🏢 1. AGENCES (7 endpoints)

### 1.1 GET - Liste des agences
```
GET /api/agences
```
**Résultat attendu:** Liste de 3 agences (Tunis, Bizerte, Sfax)

### 1.2 GET - Détails d'une agence
```
GET /api/agences/1
```
**Résultat attendu:** Détails de l'Agence Centre (Tunis)

### 1.3 POST - Créer une agence
```
POST /api/agences
Content-Type: application/json

{
  "nom": "Agence Test",
  "ville": "Sousse",
  "adresse": "Avenue Test",
  "telephone": "73111222"
}
```
**Résultat attendu:** 201 Created + nouvelle agence

### 1.4 PUT - Modifier une agence
```
PUT /api/agences/1
Content-Type: application/json

{
  "nom": "Agence Centre Modifiée",
  "ville": "Tunis",
  "adresse": "123 Avenue Habib Bourguiba",
  "telephone": "71123456"
}
```
**Résultat attendu:** 200 OK + agence modifiée

### 1.5 DELETE - Supprimer une agence
```
DELETE /api/agences/4
```
**Résultat attendu:** 204 No Content

### 1.6 GET - Agences avec contrats > montant (KEYWORD QUERY 3)
```
GET /api/agences/contrats-montant?montant=400
```
**Résultat attendu:** Agences ayant des contrats > 400€

### 1.7 GET - Chiffre d'affaires par agence (JPQL QUERY 2)
```
GET /api/agences/chiffre-affaires
```
**Résultat attendu:** 
```json
[
  {
    "idAgence": 1,
    "nomAgence": "Agence Centre",
    "ville": "Tunis",
    "chiffreAffaires": 4010.00
  },
  {
    "idAgence": 2,
    "nomAgence": "Agence Nord",
    "ville": "Bizerte",
    "chiffreAffaires": 875.00
  }
]
```

---

## 👥 2. CLIENTS (6 endpoints)

### 2.1 GET - Liste des clients
```
GET /api/clients
```
**Résultat attendu:** Liste de 5 clients

### 2.2 GET - Détails d'un client
```
GET /api/clients/1
```
**Résultat attendu:** Jean Dupont

### 2.3 POST - Créer un client
```
POST /api/clients
Content-Type: application/json

{
  "nom": "Nouveau",
  "prenom": "Client",
  "email": "nouveau.client@example.com",
  "telephone": "0677777777",
  "numPermis": "PM777777",
  "dateInscription": "2026-12-11"
}
```
**Résultat attendu:** 201 Created

### 2.4 PUT - Modifier un client
```
PUT /api/clients/1
Content-Type: application/json

{
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont.updated@example.com",
  "telephone": "0612345678",
  "numPermis": "PM123456",
  "dateInscription": "2026-01-15"
}
```
**Résultat attendu:** 200 OK

### 2.5 DELETE - Supprimer un client
```
DELETE /api/clients/6
```
**Résultat attendu:** 204 No Content

### 2.6 GET - Top 5 clients par réservations (JPQL QUERY 4)
```
GET /api/clients/top5
```
**Résultat attendu:**
```json
[
  {
    "idClient": 1,
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "jean.dupont@example.com",
    "nombreReservations": 4
  },
  {
    "idClient": 2,
    "nom": "Martin",
    "prenom": "Sophie",
    "email": "sophie.martin@example.com",
    "nombreReservations": 3
  }
]
```

---

## 📄 3. CONTRATS (8 endpoints)

### 3.1 GET - Liste des contrats
```
GET /api/contrats
```
**Résultat attendu:** Liste de 10 contrats

### 3.2 GET - Détails d'un contrat
```
GET /api/contrats/1
```
**Résultat attendu:** Détails du contrat avec montant 480.00

### 3.3 POST - Créer un contrat
```
POST /api/contrats
Content-Type: application/json

{
  "dateSignature": "2026-12-11",
  "montantTotal": 350.00,
  "valide": true,
  "paiements": []
}
```
**Résultat attendu:** 201 Created

### 3.4 PUT - Modifier un contrat
```
PUT /api/contrats/1
Content-Type: application/json

{
  "dateSignature": "2026-08-30",
  "montantTotal": 500.00,
  "valide": true,
  "paiements": []
}
```
**Résultat attendu:** 200 OK

### 3.5 DELETE - Supprimer un contrat
```
DELETE /api/contrats/11
```
**Résultat attendu:** 204 No Content

### 3.6 GET - Contrats par client (KEYWORD QUERY 1)
```
GET /api/contrats/client?nom=Dupont&prenom=Jean
```
**Résultat attendu:** 4 contrats de Jean Dupont

### 3.7 GET - Contrats à échéance < N heures (JPQL QUERY 3)
```
GET /api/contrats/echeance?heures=240
```
**Résultat attendu:** Contrats arrivant à échéance dans les 10 jours

### 3.8 POST - Affecter contrat à réservation (SERVICE AFFECTATION)
```
POST /api/contrats/affecter-reservation?dateSignature=2026-12-11&dateDebut=2026-12-10&dateFin=2026-12-15
```
**Résultat attendu:** 201 Created + contrat affecté

---

## 👔 4. EMPLOYÉS (5 endpoints)

### 4.1 GET - Liste des employés
```
GET /api/employes
```
**Résultat attendu:** Liste de 3 employés

### 4.2 GET - Détails d'un employé
```
GET /api/employes/1
```
**Résultat attendu:** Ahmed Trabelsi (MANAGER)

### 4.3 POST - Créer un employé
```
POST /api/employes
Content-Type: application/json

{
  "nom": "Nouveau",
  "prenom": "Employe",
  "role": "AGENT",
  "agenceId": 1
}
```
**Résultat attendu:** 201 Created

### 4.4 PUT - Modifier un employé
```
PUT /api/employes/1
Content-Type: application/json

{
  "nom": "Trabelsi",
  "prenom": "Ahmed",
  "role": "MANAGER",
  "agenceId": 1
}
```
**Résultat attendu:** 200 OK

### 4.5 DELETE - Supprimer un employé
```
DELETE /api/employes/4
```
**Résultat attendu:** 204 No Content

---

## 🛠️ 5. ÉQUIPEMENTS (6 endpoints)

### 5.1 GET - Liste des équipements
```
GET /api/equipements
```
**Résultat attendu:** 4 équipements (GPS, Climatisation, Siège Bébé, Bluetooth)

### 5.2 GET - Détails d'un équipement
```
GET /api/equipements/1
```
**Résultat attendu:** GPS

### 5.3 POST - Créer un équipement
```
POST /api/equipements
Content-Type: application/json

{
  "libelle": "Porte-bagages"
}
```
**Résultat attendu:** 201 Created

### 5.4 PUT - Modifier un équipement
```
PUT /api/equipements/1
Content-Type: application/json

{
  "libelle": "GPS Premium"
}
```
**Résultat attendu:** 200 OK

### 5.5 DELETE - Supprimer un équipement
```
DELETE /api/equipements/5
```
**Résultat attendu:** 204 No Content

---

## 🔧 6. MAINTENANCES (5 endpoints)

### 6.1 GET - Liste des maintenances
```
GET /api/maintenances
```
**Résultat attendu:** 2 maintenances

### 6.2 GET - Détails d'une maintenance
```
GET /api/maintenances/1
```
**Résultat attendu:** Révision complète

### 6.3 POST - Créer une maintenance
```
POST /api/maintenances
Content-Type: application/json

{
  "dateDebut": "2026-12-15",
  "dateFin": "2026-12-16",
  "description": "Changement freins",
  "vehiculeId": 1
}
```
**Résultat attendu:** 201 Created

### 6.4 PUT - Modifier une maintenance
```
PUT /api/maintenances/1
Content-Type: application/json

{
  "dateDebut": "2026-11-01",
  "dateFin": "2026-11-06",
  "description": "Révision complète + diagnostic",
  "vehiculeId": 6
}
```
**Résultat attendu:** 200 OK

### 6.5 DELETE - Supprimer une maintenance
```
DELETE /api/maintenances/3
```
**Résultat attendu:** 204 No Content

---

## 💳 7. PAIEMENTS (5 endpoints)

### 7.1 GET - Liste des paiements
```
GET /api/paiements
```
**Résultat attendu:** 6 paiements

### 7.2 GET - Détails d'un paiement
```
GET /api/paiements/1
```
**Résultat attendu:** Paiement de 200.00€

### 7.3 POST - Créer un paiement
```
POST /api/paiements
Content-Type: application/json

{
  "montant": 150.00,
  "datePaiement": "2026-12-11",
  "modePaiement": "CARTE",
  "contratId": 1
}
```
**Résultat attendu:** 201 Created

### 7.4 PUT - Modifier un paiement
```
PUT /api/paiements/1
Content-Type: application/json

{
  "montant": 250.00,
  "datePaiement": "2026-08-30",
  "modePaiement": "CARTE",
  "contratId": 1
}
```
**Résultat attendu:** 200 OK

### 7.5 DELETE - Supprimer un paiement
```
DELETE /api/paiements/7
```
**Résultat attendu:** 204 No Content

---

## 📅 8. RÉSERVATIONS (8 endpoints)

### 8.1 GET - Liste des réservations
```
GET /api/reservations
```
**Résultat attendu:** 12 réservations

### 8.2 GET - Détails d'une réservation
```
GET /api/reservations/1
```
**Résultat attendu:** Réservation de Jean Dupont

### 8.3 POST - Créer une réservation
```
POST /api/reservations
Content-Type: application/json

{
  "dateDebut": "2027-01-10",
  "dateFin": "2027-01-15",
  "statut": "CONFIRMEE",
  "vehiculeId": 1,
  "clientId": 1
}
```
**Résultat attendu:** 201 Created

### 8.4 PUT - Modifier une réservation
```
PUT /api/reservations/1
Content-Type: application/json

{
  "dateDebut": "2026-09-01",
  "dateFin": "2026-09-06",
  "statut": "TERMINEE",
  "vehiculeId": 1,
  "clientId": 1
}
```
**Résultat attendu:** 200 OK

### 8.5 DELETE - Supprimer une réservation
```
DELETE /api/reservations/13
```
**Résultat attendu:** 204 No Content

### 8.6 GET - Réservations client-vehicule entre dates (KEYWORD QUERY 2)
```
GET /api/reservations/client-vehicule?clientId=1&vehiculeId=1&dateDebut=2026-09-01&dateFin=2026-12-31
```
**Résultat attendu:** Réservations de Jean Dupont pour le véhicule TUN-1234

### 8.7 PUT - Affecter réservation à client (SERVICE AFFECTATION)
```
PUT /api/reservations/1/affecter-client?nom=Dupont&prenom=Jean
```
**Résultat attendu:** 200 OK

### 8.8 POST - Créer réservation avec contrat (SERVICE AFFECTATION)
```
POST /api/reservations/avec-contrat
Content-Type: application/json

{
  "dateDebut": "2027-01-20",
  "dateFin": "2027-01-25",
  "statut": "CONFIRMEE",
  "vehiculeId": 2,
  "clientId": 2,
  "dateSignature": "2027-01-15",
  "montantTotal": 450.00
}
```
**Résultat attendu:** 201 Created + réservation + contrat

---

## 🚗 9. VÉHICULES (8 endpoints)

### 9.1 GET - Liste des véhicules
```
GET /api/vehicules
```
**Résultat attendu:** 6 véhicules

### 9.2 GET - Détails d'un véhicule
```
GET /api/vehicules/1
```
**Résultat attendu:** Peugeot 308 (TUN-1234)

### 9.3 POST - Créer un véhicule
```
POST /api/vehicules
Content-Type: application/json

{
  "immatriculation": "TUN-TEST",
  "marque": "Renault",
  "modele": "Clio",
  "categorie": "CITADINE",
  "tarifJournalier": 80.00,
  "statut": "DISPONIBLE",
  "agenceId": 1
}
```
**Résultat attendu:** 201 Created

### 9.4 PUT - Modifier un véhicule
```
PUT /api/vehicules/1
Content-Type: application/json

{
  "immatriculation": "TUN-1234",
  "marque": "Peugeot",
  "modele": "308 Updated",
  "categorie": "BERLINE",
  "tarifJournalier": 125.00,
  "statut": "DISPONIBLE",
  "agenceId": 1
}
```
**Résultat attendu:** 200 OK

### 9.5 DELETE - Supprimer un véhicule
```
DELETE /api/vehicules/7
```
**Résultat attendu:** 204 No Content

### 9.6 GET - Véhicules disponibles (JPQL QUERY 1)
```
GET /api/vehicules/disponibles?ville=Tunis&categorie=BERLINE&dateDebut=2027-01-10&dateFin=2027-01-15
```
**Résultat attendu:** Véhicules disponibles à Tunis, catégorie BERLINE

### 9.7 PUT - Affecter véhicule à équipement (SERVICE AFFECTATION)
```
PUT /api/vehicules/1/affecter-equipement/1
```
**Résultat attendu:** 200 OK + véhicule avec équipement

### 9.8 POST - Affecter maintenance à véhicule (SERVICE AFFECTATION)
```
POST /api/maintenances (utiliser l'endpoint maintenance)
```

---

## 📊 Résumé par Catégorie

| Catégorie | Endpoints CRUD | Endpoints Métier | Total |
|-----------|----------------|------------------|-------|
| Agences | 5 | 2 (KW3, JPQL2) | 7 |
| Clients | 5 | 1 (JPQL4) | 6 |
| Contrats | 5 | 3 (KW1, JPQL3, Affectation) | 8 |
| Employés | 5 | 0 | 5 |
| Équipements | 5 | 0 | 5 |
| Maintenances | 5 | 0 | 5 |
| Paiements | 5 | 0 | 5 |
| Réservations | 5 | 3 (KW2, Affectations) | 8 |
| Véhicules | 5 | 3 (JPQL1, Affectations) | 8 |
| **TOTAL** | **45** | **12** | **57 endpoints** |

---

## 🎯 Endpoints Prioritaires pour Validation (Must Test)

### ✅ Atelier 9 - OBLIGATOIRES:

1. **GET** `/api/contrats/client?nom=Dupont&prenom=Jean` - KEYWORD QUERY 1
2. **GET** `/api/reservations/client-vehicule?clientId=1&vehiculeId=1&dateDebut=2026-09-01&dateFin=2026-12-31` - KEYWORD QUERY 2
3. **GET** `/api/agences/contrats-montant?montant=400` - KEYWORD QUERY 3
4. **GET** `/api/vehicules/disponibles?ville=Tunis&categorie=BERLINE&dateDebut=2027-01-10&dateFin=2027-01-15` - JPQL QUERY 1
5. **GET** `/api/agences/chiffre-affaires` - JPQL QUERY 2
6. **GET** `/api/contrats/echeance?heures=240` - JPQL QUERY 3
7. **GET** `/api/clients/top5` - JPQL QUERY 4

### ✅ Services d'Affectation - OBLIGATOIRES:

8. **PUT** `/api/reservations/1/affecter-client?nom=Dupont&prenom=Jean`
9. **PUT** `/api/vehicules/1/affecter-equipement/1`
10. **POST** `/api/contrats/affecter-reservation?dateSignature=...&dateDebut=...&dateFin=...`
11. **POST** `/api/reservations/avec-contrat` (body JSON)

### ✅ CRUD Basiques - RECOMMANDÉS:

12. **GET** `/api/clients` - Liste
13. **GET** `/api/clients/1` - Détails
14. **POST** `/api/clients` - Création
15. **PUT** `/api/clients/1` - Modification
16. **DELETE** `/api/clients/X` - Suppression

### ✅ AOP (Atelier 10) - Vérifier logs:

17. Créer un client → Voir logs @Before, @Around, @Audit, @AfterReturning
18. Chercher ID inexistant → Voir logs @AfterThrowing, @Exception
19. Modifier un véhicule → Voir logs @Audit (MODIFICATION)
20. Supprimer une réservation → Voir logs @Audit (SUPPRESSION)

---

## 🚀 Ordre de Test Recommandé

### Phase 1: Vérification de base (5 min)
1. GET /api/clients (vérifier que les données sont chargées)
2. GET /api/vehicules
3. GET /api/agences

### Phase 2: JPQL & Keyword Queries (10 min)
4. GET /api/clients/top5
5. GET /api/agences/chiffre-affaires
6. GET /api/contrats/client?nom=Dupont&prenom=Jean
7. GET /api/contrats/echeance?heures=240
8. GET /api/vehicules/disponibles?ville=Tunis&categorie=BERLINE&dateDebut=2027-01-10&dateFin=2027-01-15
9. GET /api/reservations/client-vehicule?clientId=1&vehiculeId=1&dateDebut=2026-09-01&dateFin=2026-12-31
10. GET /api/agences/contrats-montant?montant=400

### Phase 3: CRUD Operations (10 min)
11. POST /api/clients (créer)
12. PUT /api/clients/1 (modifier)
13. GET /api/clients/1 (vérifier modification)
14. DELETE /api/clients/6 (supprimer)

### Phase 4: Services d'Affectation (10 min)
15. PUT /api/vehicules/1/affecter-equipement/2
16. PUT /api/reservations/1/affecter-client?nom=Dupont&prenom=Jean
17. POST /api/reservations/avec-contrat
18. POST /api/contrats/affecter-reservation

### Phase 5: AOP Verification (5 min)
19. Créer un client → Capturer logs console
20. GET /api/clients/999 → Capturer exception logs
21. Modifier un véhicule → Capturer audit logs

---

## 📸 Captures d'écran Nécessaires

### Pour chaque endpoint prioritaire:
1. **Request** dans Swagger (paramètres)
2. **Response** (status code + body)
3. **Logs console** (surtout pour AOP)

### Minimum requis:
- ✅ 7 endpoints JPQL/Keyword queries
- ✅ 4-5 services d'affectation
- ✅ 3-4 exemples CRUD
- ✅ 3-4 exemples de logs AOP

---

## 💡 Conseils pour la Validation

1. **Préparer l'environnement:**
   - Base de données avec INSERT_TEST_DATA_FIXED.sql
   - Application démarrée
   - Swagger UI ouvert
   - Console visible pour logs AOP

2. **Ordre de démonstration:**
   - Commencer par les requêtes simples (GET)
   - Montrer les queries complexes (JPQL)
   - Démontrer les affectations
   - Terminer par les logs AOP

3. **En cas de problème:**
   - Toujours avoir les logs sous les yeux
   - Vérifier que les données de test sont présentes
   - Tester d'abord avec Swagger, puis montrer curl si nécessaire

4. **Points à souligner:**
   - 57 endpoints fonctionnels
   - 7 requêtes JPQL/Keyword personnalisées
   - 5 services d'affectation métier
   - AOP complet sur toutes les couches
   - Architecture propre (Controller → Service → Repository)

---

**Bonne chance pour la validation! 🍀🎉**
