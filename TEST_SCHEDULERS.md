# 🧪 Guide de Test des Services Planifiés

## 🎯 Objectif
Ce guide vous permet de tester rapidement les services planifiés sans attendre les heures réelles d'exécution.

---

## 🔧 Méthode 1 : Modifier temporairement les Cron

### Pour ContratSchedulerService

**Fichier** : `ContratSchedulerService.java`

**Remplacer** :
```java
@Scheduled(cron = "0 0 7 * * MON-FRI")  // 7h du lundi au vendredi
```

**Par** (exécution toutes les 2 minutes) :
```java
@Scheduled(cron = "0 */2 * * * *")  // Toutes les 2 minutes
```

### Pour VehiculeSchedulerService

**Fichier** : `VehiculeSchedulerService.java`

**Remplacer** :
```java
@Scheduled(cron = "0 0 1 * * *")  // 1h du matin tous les jours
```

**Par** (exécution toutes les 3 minutes) :
```java
@Scheduled(cron = "0 */3 * * * *")  // Toutes les 3 minutes
```

---

## 📊 Méthode 2 : Préparer des données de test

### Script SQL pour créer des données

```sql
-- ===================================
-- 1. CRÉER UN CLIENT
-- ===================================
INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('Martin', 'Sophie', 'sophie.martin@example.com', '0612345678', 'PM12345', CURRENT_DATE);

-- ===================================
-- 2. CRÉER UNE AGENCE
-- ===================================
INSERT INTO agence (nom, ville, adresse, telephone)
VALUES ('Agence Centre', 'Tunis', '123 Avenue Habib Bourguiba', '71123456');

-- ===================================
-- 3. CRÉER UN VÉHICULE LOUÉ
-- ===================================
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id)
VALUES ('TUN-TEST-001', 'Peugeot', '308', 'BERLINE', 120.00, 'LOUE', 1);

-- ===================================
-- 4. CRÉER UNE RÉSERVATION QUI SE TERMINE HIER
-- ===================================
-- Pour tester VehiculeSchedulerService
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES (
    DATE_SUB(CURRENT_DATE, INTERVAL 5 DAY),  -- Il y a 5 jours
    DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY),  -- Hier
    'CONFIRMEE',
    1,
    1
);

-- ===================================
-- 5. CRÉER UN CONTRAT POUR LA RÉSERVATION
-- ===================================
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES (
    DATE_SUB(CURRENT_DATE, INTERVAL 5 DAY),
    600.00,
    true,
    1
);

-- ===================================
-- 6. CRÉER UNE RÉSERVATION QUI SE TERMINE DEMAIN
-- ===================================
-- Pour tester ContratSchedulerService
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id)
VALUES ('TUN-TEST-002', 'Renault', 'Megane', 'BERLINE', 100.00, 'LOUE', 1);

INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES (
    DATE_SUB(CURRENT_DATE, INTERVAL 2 DAY),  -- Il y a 2 jours
    DATE_ADD(CURRENT_DATE, INTERVAL 1 DAY),  -- Demain
    'CONFIRMEE',
    2,
    1
);

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES (
    DATE_SUB(CURRENT_DATE, INTERVAL 2 DAY),
    300.00,
    true,
    2
);
```

---

## 🚀 Procédure de test complète

### Étape 1 : Préparer les données
1. Ouvrir un client MySQL
2. Se connecter à la base `autoloc_db`
3. Exécuter le script SQL ci-dessus

### Étape 2 : Modifier les Cron (optionnel)
1. Ouvrir `ContratSchedulerService.java`
2. Changer le cron en `0 */2 * * * *`
3. Ouvrir `VehiculeSchedulerService.java`
4. Changer le cron en `0 */3 * * * *`

### Étape 3 : Démarrer l'application
```bash
cd c:\Users\yassi\Desktop\AUTO-LOC\autoLoc
.\mvnw.cmd spring-boot:run
```

### Étape 4 : Observer les logs

**Logs attendus pour ContratSchedulerService (toutes les 2 min)** :
```
2026-12-03 10:30:00 INFO  - === Début vérification des contrats proches de l'échéance ===
2026-12-03 10:30:00 INFO  - 🔔 1 contrat(s) arrive(nt) à échéance dans les 48 heures:
2026-12-03 10:30:00 INFO  -    📋 Contrat ID: 2 | Échéance: 2026-12-04 | Jours restants: 1
2026-12-03 10:30:00 INFO  - === Fin vérification des contrats proches de l'échéance ===
```

**Logs attendus pour VehiculeSchedulerService (toutes les 3 min)** :
```
2026-12-03 10:33:00 INFO  - === Début mise à jour des statuts véhicules et réservations ===
2026-12-03 10:33:00 INFO  - 📦 Traitement de 1 réservation(s) arrivée(s) à échéance
2026-12-03 10:33:00 INFO  -    🔄 Fermeture réservation ID: 1 (date fin: 2026-12-02)
2026-12-03 10:33:00 INFO  -    🚗 Libération véhicule TUN-TEST-001 (ID: 1)
2026-12-03 10:33:00 INFO  -    ✅ Véhicule TUN-TEST-001 remis à DISPONIBLE
2026-12-03 10:33:00 INFO  - 📊 Résumé de l'exécution:
2026-12-03 10:33:00 INFO  -    - Réservations terminées: 1
2026-12-03 10:33:00 INFO  -    - Véhicules libérés: 1
2026-12-03 10:33:00 INFO  - === Fin mise à jour des statuts véhicules et réservations ===
```

### Étape 5 : Vérifier les changements en base

**Vérifier le statut du véhicule** :
```sql
SELECT immatriculation, statut FROM vehicule WHERE immatriculation = 'TUN-TEST-001';
-- Résultat attendu : statut = 'DISPONIBLE'
```

**Vérifier le statut de la réservation** :
```sql
SELECT id_reservation, date_fin, statut FROM reservation WHERE id_reservation = 1;
-- Résultat attendu : statut = 'TERMINEE'
```

---

## 🎨 Méthode 3 : Utiliser l'API REST pour simuler

### Créer un endpoint de test temporaire

Ajouter dans `ContratController.java` :

```java
@GetMapping("/test-scheduler-contrats")
@Operation(summary = "TEST UNIQUEMENT - Déclencher manuellement le scheduler contrats")
public ResponseEntity<String> testSchedulerContrats() {
    contratSchedulerService.verifierContratsProchesEcheance();
    return ResponseEntity.ok("Scheduler contrats exécuté manuellement");
}
```

Ajouter dans `VehiculeController.java` :

```java
@PostMapping("/test-scheduler-vehicules")
@Operation(summary = "TEST UNIQUEMENT - Déclencher manuellement le scheduler véhicules")
public ResponseEntity<String> testSchedulerVehicules() {
    vehiculeSchedulerService.mettreAJourStatutVehiculesEtReservations();
    return ResponseEntity.ok("Scheduler véhicules exécuté manuellement");
}
```

Puis appeler via Swagger UI ou curl :
```bash
curl http://localhost:8081/api/contrats/test-scheduler-contrats
curl -X POST http://localhost:8081/api/vehicules/test-scheduler-vehicules
```

---

## 📋 Checklist de test

### Test ContratSchedulerService
- [ ] Données de test créées (contrat avec échéance < 48h)
- [ ] Cron modifié (optionnel)
- [ ] Application démarrée
- [ ] Logs affichent les contrats trouvés
- [ ] Nombre de contrats correct
- [ ] Informations détaillées présentes

### Test VehiculeSchedulerService
- [ ] Données de test créées (réservation terminée + véhicule LOUE)
- [ ] Cron modifié (optionnel)
- [ ] Application démarrée
- [ ] Logs affichent le traitement
- [ ] Statut réservation changé en TERMINEE
- [ ] Statut véhicule changé en DISPONIBLE
- [ ] Compteurs corrects dans le résumé

---

## 🐛 Dépannage

### Problème : Aucun log de scheduler n'apparaît

**Solutions** :
1. Vérifier que `@EnableScheduling` est présent dans `AutoLocApplication`
2. Vérifier le niveau de logs dans `application.properties` :
   ```properties
   logging.level.tn.esprit.autoloc.service.scheduler=INFO
   ```
3. Vérifier que les classes sont bien dans le package `tn.esprit.autoloc.service.scheduler`

### Problème : Le scheduler s'exécute mais ne trouve rien

**Solutions** :
1. Vérifier les données de test avec :
   ```sql
   SELECT * FROM reservation WHERE date_fin < CURRENT_DATE AND statut != 'TERMINEE';
   SELECT * FROM contrat WHERE valide = true;
   ```
2. Vérifier les dates dans les données de test

### Problème : Erreur NullPointerException

**Cause probable** : Réservation sans véhicule ou contrat sans réservation

**Solution** : Vérifier l'intégrité des données :
```sql
SELECT r.id_reservation, r.vehicule_id, r.client_id, c.id_contrat
FROM reservation r
LEFT JOIN contrat c ON c.reservation_id = r.id_reservation
WHERE r.vehicule_id IS NULL OR r.client_id IS NULL;
```

---

## 🔄 Remettre en production

**N'oubliez pas de remettre les vrais Cron avant le déploiement !**

```java
// ContratSchedulerService
@Scheduled(cron = "0 0 7 * * MON-FRI")  // ← Remettre

// VehiculeSchedulerService
@Scheduled(cron = "0 0 1 * * *")  // ← Remettre
```

Et supprimer les endpoints de test si vous en avez créés.

---

## 📊 Expressions Cron utiles pour les tests

| Expression | Description | Usage |
|------------|-------------|-------|
| `0 */1 * * * *` | Toutes les 1 minute | Test rapide |
| `0 */2 * * * *` | Toutes les 2 minutes | Test modéré |
| `0 */5 * * * *` | Toutes les 5 minutes | Test lent |
| `*/30 * * * * *` | Toutes les 30 secondes | Test très rapide |
| `0 0 * * * *` | Toutes les heures | Test réaliste |

---

**Bonne chance avec vos tests !** 🚀

