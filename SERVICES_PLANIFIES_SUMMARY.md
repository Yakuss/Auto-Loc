# 📅 Services Planifiés (Scheduled Services) - Documentation

## 🎯 Vue d'ensemble

Deux services planifiés ont été implémentés pour automatiser la gestion des contrats et des véhicules :

1. **ContratSchedulerService** - Vérification des contrats arrivant à échéance
2. **VehiculeSchedulerService** - Mise à jour automatique des statuts véhicules et réservations

---

## ⚙️ Configuration Spring Scheduling

### Activation du scheduling

Dans `AutoLocApplication.java`, l'annotation `@EnableScheduling` a été ajoutée :

```java
@SpringBootApplication
@EnableScheduling  // ← Active le support des tâches planifiées
public class AutoLocApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutoLocApplication.class, args);
    }
}
```

---

## 1️⃣ ContratSchedulerService

### 📋 Description
Service planifié qui identifie les contrats arrivant à échéance sous 48 heures.

### ⏰ Planning d'exécution
- **Fréquence** : Tous les jours de la semaine (Lundi au Vendredi)
- **Heure** : 7h00 du matin
- **Expression Cron** : `0 0 7 * * MON-FRI`

### 📊 Détail de l'expression Cron

```
 ┌─────────── seconde (0)
 │ ┌───────── minute (0)
 │ │ ┌─────── heure (7)
 │ │ │ ┌───── jour du mois (*)
 │ │ │ │ ┌─── mois (*)
 │ │ │ │ │ ┌─ jour de la semaine (MON-FRI)
 │ │ │ │ │ │
 0 0 7 * * MON-FRI
```

### 🔍 Logique métier

```java
@Scheduled(cron = "0 0 7 * * MON-FRI")
@Transactional(readOnly = true)
public void verifierContratsProchesEcheance()
```

**Étapes d'exécution :**

1. **Calcul de la période** : 
   - Date du jour
   - Date dans 48 heures

2. **Récupération des contrats** :
   - Récupère tous les contrats actifs
   - Filtre ceux dont la réservation se termine dans les 48 heures

3. **Critères de sélection** :
   - Contrat valide (`valide = true`)
   - Réservation associée existante
   - Date de fin de réservation entre aujourd'hui et J+2

4. **Affichage des résultats** :
   - Nombre de contrats concernés
   - ID du contrat
   - Date d'échéance
   - Jours restants
   - Montant total
   - Immatriculation du véhicule

### 📝 Exemple de logs

```
2026-12-03 07:00:00 INFO  - === Début vérification des contrats proches de l'échéance ===
2026-12-03 07:00:01 INFO  - 🔔 3 contrat(s) arrive(nt) à échéance dans les 48 heures:
2026-12-03 07:00:01 INFO  -    📋 Contrat ID: 5 | Échéance: 2026-12-04 | Jours restants: 1 | Montant: 450.00 | Véhicule: TUN-1234
2026-12-03 07:00:01 INFO  -    📋 Contrat ID: 7 | Échéance: 2026-12-05 | Jours restants: 2 | Montant: 600.00 | Véhicule: TUN-5678
2026-12-03 07:00:01 INFO  -    📋 Contrat ID: 12 | Échéance: 2026-12-05 | Jours restants: 2 | Montant: 300.00 | Véhicule: TUN-9012
2026-12-03 07:00:01 INFO  - === Fin vérification des contrats proches de l'échéance ===
```

### 🔮 Extensions possibles

Le service peut être étendu pour :
- ✉️ Envoyer des notifications email aux clients
- 📱 Envoyer des SMS de rappel
- 🔔 Créer des alertes dans le système
- 📊 Générer des rapports automatiques
- 💾 Archiver les informations dans une table dédiée

---

## 2️⃣ VehiculeSchedulerService

### 📋 Description
Service planifié qui remet automatiquement le statut des véhicules à DISPONIBLE à la fin d'une location et ferme les réservations.

### ⏰ Planning d'exécution
- **Fréquence** : Tous les jours (7j/7)
- **Heure** : 1h00 du matin
- **Expression Cron** : `0 0 1 * * *`

### 📊 Détail de l'expression Cron

```
 ┌─────────── seconde (0)
 │ ┌───────── minute (0)
 │ │ ┌─────── heure (1)
 │ │ │ ┌───── jour du mois (*)
 │ │ │ │ ┌─── mois (*)
 │ │ │ │ │ ┌─ jour de la semaine (*)
 │ │ │ │ │ │
 0 0 1 * * *
```

### 🔍 Logique métier

```java
@Scheduled(cron = "0 0 1 * * *")
@Transactional
public void mettreAJourStatutVehiculesEtReservations()
```

**Étapes d'exécution :**

1. **Identification des réservations terminées** :
   - Statut : `CONFIRMEE` ou `EN_ATTENTE`
   - Date de fin < date du jour

2. **Pour chaque réservation trouvée** :
   
   a) **Fermeture de la réservation** :
   - Change le statut en `TERMINEE`
   - Sauvegarde en base de données
   
   b) **Libération du véhicule** :
   - Vérifie que le véhicule est en statut `LOUE`
   - Change le statut en `DISPONIBLE`
   - Sauvegarde en base de données

3. **Génération du rapport** :
   - Nombre de réservations terminées
   - Nombre de véhicules libérés

### 📝 Exemple de logs

```
2026-12-03 01:00:00 INFO  - === Début mise à jour des statuts véhicules et réservations ===
2026-12-03 01:00:01 INFO  - 📦 Traitement de 5 réservation(s) arrivée(s) à échéance
2026-12-03 01:00:01 INFO  -    🔄 Fermeture réservation ID: 10 (date fin: 2026-12-02)
2026-12-03 01:00:01 INFO  -    🚗 Libération véhicule TUN-1234 (ID: 3)
2026-12-03 01:00:01 INFO  -    ✅ Véhicule TUN-1234 remis à DISPONIBLE
2026-12-03 01:00:02 INFO  -    🔄 Fermeture réservation ID: 15 (date fin: 2026-12-02)
2026-12-03 01:00:02 INFO  -    🚗 Libération véhicule TUN-5678 (ID: 7)
2026-12-03 01:00:02 INFO  -    ✅ Véhicule TUN-5678 remis à DISPONIBLE
2026-12-03 01:00:02 INFO  - 📊 Résumé de l'exécution:
2026-12-03 01:00:02 INFO  -    - Réservations terminées: 5
2026-12-03 01:00:02 INFO  -    - Véhicules libérés: 5
2026-12-03 01:00:02 INFO  - === Fin mise à jour des statuts véhicules et réservations ===
```

### 🛡️ Gestion des cas particuliers

**Cas 1 : Véhicule en maintenance**
```
⚠️ Véhicule TUN-9999 non libéré (statut actuel: MAINTENANCE)
```
→ Le véhicule reste en maintenance, ne passe pas à DISPONIBLE

**Cas 2 : Réservation sans véhicule**
```
⚠️ Réservation 25 sans véhicule associé
```
→ La réservation est fermée mais aucun véhicule n'est libéré

**Cas 3 : Erreur sur une réservation**
```
❌ Erreur lors du traitement de la réservation 30: NullPointerException
```
→ Continue le traitement des autres réservations

---

## 🔧 Configuration des expressions Cron

### Format général
```
┌───────────── seconde (0-59)
│ ┌───────────── minute (0-59)
│ │ ┌───────────── heure (0-23)
│ │ │ ┌───────────── jour du mois (1-31)
│ │ │ │ ┌───────────── mois (1-12 ou JAN-DEC)
│ │ │ │ │ ┌───────────── jour de la semaine (0-7 ou SUN-SAT)
│ │ │ │ │ │
* * * * * *
```

### Exemples d'expressions Cron

| Expression | Description |
|------------|-------------|
| `0 0 1 * * *` | Tous les jours à 1h00 |
| `0 0 7 * * MON-FRI` | Du lundi au vendredi à 7h00 |
| `0 0 */6 * * *` | Toutes les 6 heures |
| `0 30 9 * * *` | Tous les jours à 9h30 |
| `0 0 12 * * SUN` | Tous les dimanches à 12h00 |
| `0 0 0 1 * *` | Le 1er de chaque mois à minuit |
| `0 */15 * * * *` | Toutes les 15 minutes |

---

## 🧪 Tests et Validation

### Test manuel avec Cron modifié

Pour tester rapidement, vous pouvez modifier temporairement l'expression Cron :

#### Test ContratSchedulerService (toutes les 2 minutes)
```java
@Scheduled(cron = "0 */2 * * * *")  // Toutes les 2 minutes
```

#### Test VehiculeSchedulerService (toutes les 5 minutes)
```java
@Scheduled(cron = "0 */5 * * * *")  // Toutes les 5 minutes
```

### Scénario de test complet

**1. Préparer les données de test**
```sql
-- Créer un véhicule
INSERT INTO vehicule (immatriculation, marque, modele, statut, tarif_journalier) 
VALUES ('TEST-001', 'Toyota', 'Corolla', 'LOUE', 100.00);

-- Créer un client
INSERT INTO client (nom, prenom, email) 
VALUES ('Test', 'User', 'test@example.com');

-- Créer une réservation qui se termine hier
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id)
VALUES ('2026-11-30', '2026-12-02', 'CONFIRMEE', 1, 1);

-- Créer un contrat avec échéance dans 1 jour
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id)
VALUES ('2026-11-30', 300.00, true, 1);
```

**2. Démarrer l'application**
```bash
.\mvnw.cmd spring-boot:run
```

**3. Observer les logs**
- Les services s'exécuteront selon le planning défini
- Les logs afficheront les opérations effectuées

---

## 📊 Monitoring et Logs

### Niveau de logs recommandé

Dans `application.properties` :
```properties
# Logs pour les services planifiés
logging.level.tn.esprit.autoloc.service.scheduler=INFO

# Logs Spring Scheduling (optionnel, pour debug)
logging.level.org.springframework.scheduling=DEBUG
```

### Métriques importantes à surveiller

1. **Nombre de contrats à échéance** : Tendance hebdomadaire
2. **Nombre de véhicules libérés** : Doit correspondre aux réservations terminées
3. **Erreurs d'exécution** : À monitorer quotidiennement
4. **Durée d'exécution** : Ne doit pas dépasser quelques secondes

---

## ⚠️ Considérations importantes

### 1. Transactions
- Les services utilisent `@Transactional` pour garantir l'intégrité des données
- En cas d'erreur, les modifications sont rollback automatiquement

### 2. Performance
- Lecture optimisée avec `@Transactional(readOnly = true)` pour ContratSchedulerService
- Filtrage en mémoire pour éviter des requêtes complexes

### 3. Gestion d'erreurs
- Try-catch global pour éviter l'arrêt du scheduler
- Try-catch par réservation pour continuer le traitement des autres

### 4. Timezone
- Par défaut, Spring utilise le timezone du serveur
- Pour spécifier un timezone : `@Scheduled(cron = "...", zone = "Europe/Paris")`

### 5. Redémarrage de l'application
- Les tâches manquées pendant un arrêt ne sont PAS exécutées
- Envisager Spring Batch pour les traitements critiques nécessitant une reprise

---

## 🚀 Améliorations futures

### Notifications
```java
@Autowired
private EmailService emailService;

// Dans verifierContratsProchesEcheance()
for (Contrat contrat : contratsProchesEcheance) {
    emailService.envoyerRappelEcheance(
        contrat.getReservation().getClient().getEmail(),
        contrat
    );
}
```

### Persistance des exécutions
```java
@Entity
public class SchedulerExecution {
    private Long id;
    private String serviceName;
    private LocalDateTime executionDate;
    private Integer itemsProcessed;
    private String status;
    private String errorMessage;
}
```

### Configuration externalisée
```properties
# application.properties
scheduler.contrat.cron=0 0 7 * * MON-FRI
scheduler.vehicule.cron=0 0 1 * * *
scheduler.contrat.delai-echeance-jours=2
```

---

## 📚 Références

- [Spring Scheduling Documentation](https://docs.spring.io/spring-framework/reference/integration/scheduling.html)
- [Cron Expression Generator](https://www.freeformatter.com/cron-expression-generator-quartz.html)
- [Spring @Scheduled Annotation](https://www.baeldung.com/spring-scheduled-tasks)

---

## ✅ Checklist d'implémentation

- [x] Activation du scheduling avec `@EnableScheduling`
- [x] Création de `ContratSchedulerService`
- [x] Création de `VehiculeSchedulerService`
- [x] Configuration des expressions Cron
- [x] Logging approprié avec Slf4j
- [x] Gestion des transactions
- [x] Gestion des erreurs
- [x] Documentation complète

---

**Date de création** : Décembre 2026  
**Version Spring Boot** : 3.3.1  
**Version Java** : 17

