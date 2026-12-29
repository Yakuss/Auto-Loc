# 🧪 Guide de Test - Spring AOP

## 🚀 Démarrage rapide

### 1. Démarrer l'application
```bash
cd c:\Users\yassi\Desktop\AUTO-LOC\autoLoc
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

### 2. Vérifier que AOP est activé

Dans les logs de démarrage, chercher:
```
INFO - Starting AOPAutoConfiguration
INFO - Proxy creation enabled
```

---

## 📋 Tests à réaliser

### ✅ Test 1: Logging basique (@Before, @After, @AfterReturning)

**Endpoint:** `GET /api/clients`

**Commande curl:**
```bash
curl http://localhost:8081/api/clients
```

**Logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ [BEFORE] Exécution de la méthode: ClientServiceImpl.findAll
║ Paramètres: Aucun
╚═══════════════════════════════════════════════════════════════

⏱️  [PERFORMANCE] Début de mesure: ClientServiceImpl.findAll

╔═══════════════════════════════════════════════════════════════
║ ⏱️  [PERFORMANCE] Méthode: ClientServiceImpl.findAll
║ Temps d'exécution: XX ms
║ Niveau de performance: 🟢 EXCELLENT (< 50ms)
║ Statut: ✅ SUCCÈS
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ [AFTER RETURNING] Retour réussi de: ClientServiceImpl.findAll
║ Type de retour: List
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ [AFTER] Fin de la méthode: ClientServiceImpl.findAll
╚═══════════════════════════════════════════════════════════════
```

---

### ✅ Test 2: Performance monitoring (@Around)

**Endpoint:** `GET /api/contrats`

**Commande curl:**
```bash
curl http://localhost:8081/api/contrats
```

**Logs attendus:**
```
⏱️  [PERFORMANCE] Début de mesure: ContratServiceImpl.findAll

╔═══════════════════════════════════════════════════════════════
║ ⏱️  [PERFORMANCE] Méthode: ContratServiceImpl.findAll
║ Temps d'exécution: 123 ms
║ Niveau de performance: 🟡 BON (< 200ms)
║ Statut: ✅ SUCCÈS
╚═══════════════════════════════════════════════════════════════
```

**À vérifier:**
- ✅ Temps d'exécution affiché
- ✅ Niveau de performance (🟢🟡🟠🔴⚫)
- ✅ Statut de succès

---

### ✅ Test 3: Audit de création (@AfterReturning sur create)

**Endpoint:** `POST /api/clients`

**Body JSON:**
```json
{
  "nom": "Test",
  "prenom": "AOP",
  "email": "test.aop@example.com",
  "telephone": "0699999999",
  "numPermis": "PM999999",
  "dateInscription": "2026-12-11"
}
```

**Commande curl:**
```bash
curl -X POST http://localhost:8081/api/clients \
  -H "Content-Type: application/json" \
  -d "{\"nom\":\"Test\",\"prenom\":\"AOP\",\"email\":\"test.aop@example.com\",\"telephone\":\"0699999999\",\"numPermis\":\"PM999999\",\"dateInscription\":\"2026-12-11\"}"
```

**Logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ [BEFORE] Exécution de la méthode: ClientServiceImpl.create
║ Paramètres: [ClientRequestDTO(...)]
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ 📝 [AUDIT - CRÉATION] 11/12/2026 16:30:45
║ Service: ClientServiceImpl
║ Méthode: create
║ Action: CRÉATION D'UNE NOUVELLE ENTITÉ
║ Données fournies: Client(nom=Test, prenom=AOP, ...)
║ Résultat: Client créé avec succès
║ Détails: Client(id=X, nom=Test, prenom=AOP)
║ ✅ OPÉRATION TERMINÉE AVEC SUCCÈS
╚═══════════════════════════════════════════════════════════════
```

**À vérifier:**
- ✅ Log @Before
- ✅ Log @Around (performance)
- ✅ Log @Audit (CRÉATION)
- ✅ Log @AfterReturning
- ✅ Log @After

---

### ✅ Test 4: Audit de modification (@AfterReturning sur update)

**Endpoint:** `PUT /api/vehicules/1`

**Body JSON:**
```json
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

**Logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ ✏️  [AUDIT - MODIFICATION] 11/12/2026 16:32:10
║ Service: VehiculeServiceImpl
║ Méthode: update
║ Action: MODIFICATION D'UNE ENTITÉ EXISTANTE
║ ID de l'entité: 1
║ Nouvelles données: VehiculeRequestDTO(...)
║ Résultat: Vehicule modifié avec succès
║ ✅ OPÉRATION TERMINÉE AVEC SUCCÈS
╚═══════════════════════════════════════════════════════════════
```

---

### ✅ Test 5: Audit de suppression (@AfterReturning sur delete)

**Endpoint:** `DELETE /api/clients/999` (ID inexistant pour provoquer exception aussi)

**Commande curl:**
```bash
curl -X DELETE http://localhost:8081/api/clients/999
```

**Si l'entité existe, logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ 🗑️  [AUDIT - SUPPRESSION] 11/12/2026 16:35:00
║ Service: ClientServiceImpl
║ Méthode: deleteById
║ Action: SUPPRESSION D'UNE ENTITÉ
║ ID de l'entité supprimée: 999
║ ⚠️  ENTITÉ SUPPRIMÉE DE LA BASE DE DONNÉES
╚═══════════════════════════════════════════════════════════════
```

---

### ✅ Test 6: Exception handling (@AfterThrowing)

**Endpoint:** `GET /api/clients/999` (ID inexistant)

**Commande curl:**
```bash
curl http://localhost:8081/api/clients/999
```

**Logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ [BEFORE] Exécution de la méthode: ClientServiceImpl.findById
║ Paramètres: [999]
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ ❌ [EXCEPTION] 🟡 ATTENTION - 11/12/2026 16:40:30.123
║ Service: ClientServiceImpl
║ Méthode: findById
║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
║ Type d'exception: EntityNotFoundException
║ Message: Client non trouvé avec l'ID: 999
║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
║ Paramètres ayant causé l'erreur:
║   [0] 999
║ ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
║ Stack trace (premières lignes):
║   at tn.esprit.autoloc.service.ClientServiceImpl.findById(...)
║   ... X lignes supplémentaires
╚═══════════════════════════════════════════════════════════════

💡 Suggestion: Vérifiez que l'entité existe dans la base de données
💡 Méthode concernée: ClientServiceImpl.findById

╔═══════════════════════════════════════════════════════════════
║ [AFTER THROWING] Exception dans: ClientServiceImpl.findById
║ Type d'exception: EntityNotFoundException
║ Message: Client non trouvé avec l'ID: 999
║ Paramètres qui ont causé l'erreur: [999]
╚═══════════════════════════════════════════════════════════════

╔═══════════════════════════════════════════════════════════════
║ [AFTER] Fin de la méthode: ClientServiceImpl.findById
╚═══════════════════════════════════════════════════════════════
```

**À vérifier:**
- ✅ Log @Before (normal)
- ✅ Log @AfterThrowing (ExceptionHandlingAspect)
- ✅ Log @AfterThrowing (LoggingAspect)
- ✅ Log @After (s'exécute même avec exception)
- ✅ Sévérité correcte (🟡 ATTENTION pour EntityNotFoundException)
- ✅ Suggestion de résolution

---

### ✅ Test 7: Audit d'affectation (@AfterReturning sur affecter*)

**Endpoint:** `PUT /api/vehicules/1/affecter-equipement/1`

**Commande curl:**
```bash
curl -X PUT http://localhost:8081/api/vehicules/1/affecter-equipement/1
```

**Logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ 🔗 [AUDIT - AFFECTATION] 11/12/2026 16:45:00
║ Service: VehiculeServiceImpl
║ Méthode: affecterVehiculeAEquipement
║ Action: AFFECTATION / ASSOCIATION D'ENTITÉS
║ Paramètres d'affectation: 1, 1
║ Résultat: Affectation réalisée avec succès
║ Détails: VehiculeDTO(id=1, equipements=[...])
║ ✅ AFFECTATION TERMINÉE AVEC SUCCÈS
╚═══════════════════════════════════════════════════════════════
```

---

### ✅ Test 8: Opération lente (> 1 seconde)

Pour simuler une opération lente, vous pouvez ajouter temporairement un `Thread.sleep()` dans un service:

```java
@Override
public List<Client> findAll() {
    try {
        Thread.sleep(1500); // Simuler lenteur
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
    return clientRepository.findAll();
}
```

**Logs attendus:**
```
╔═══════════════════════════════════════════════════════════════
║ ⏱️  [PERFORMANCE] Méthode: ClientServiceImpl.findAll
║ Temps d'exécution: 1534 ms
║ Niveau de performance: ⚫ TRÈS LENT (> 1s)
║ Statut: ✅ SUCCÈS
╚═══════════════════════════════════════════════════════════════

⚠️  ATTENTION: La méthode ClientServiceImpl.findAll a pris plus de 1 seconde (1534ms)
```

---

## 📸 Captures d'écran à faire

### Pour le rapport:

1. **Console - Logs de démarrage**
   - Montrer l'initialisation des aspects

2. **Swagger UI - Test création**
   - Request body
   - Response 201 Created

3. **Console - Logs @Before/@After/@AfterReturning**
   - Logs complets d'une opération réussie

4. **Console - Logs @Audit (CRÉATION)**
   - Log d'audit formaté avec 📝

5. **Console - Logs @Around (Performance)**
   - Mesure de temps avec niveau de performance 🟢🟡🟠

6. **Swagger UI - Test exception**
   - Request avec ID 999
   - Response 404 Not Found

7. **Console - Logs @AfterThrowing**
   - Exception complète avec stack trace

8. **Console - Logs @Audit (MODIFICATION)**
   - Log d'audit formaté avec ✏️

9. **Console - Logs @Audit (AFFECTATION)**
   - Log d'audit formaté avec 🔗

10. **Console - Logs de performance lente**
    - Warning pour > 1 seconde

---

## ✅ Checklist de validation

Vérifier que tous ces éléments apparaissent dans les logs:

### Advices:
- [ ] @Before exécuté avant chaque méthode
- [ ] @After exécuté après chaque méthode (success ou échec)
- [ ] @AfterReturning exécuté seulement si succès
- [ ] @AfterThrowing exécuté seulement si exception
- [ ] @Around enveloppe complètement la méthode

### Aspects:
- [ ] LoggingAspect actif
- [ ] PerformanceAspect actif et mesure le temps
- [ ] ExceptionHandlingAspect attrape les exceptions
- [ ] AuditAspect log les opérations CRUD

### Pointcuts:
- [ ] serviceMethods() cible tous les services
- [ ] createOperations() cible les create*
- [ ] updateOperations() cible les update*
- [ ] deleteOperations() cible les delete*
- [ ] affectationOperations() cible les affecter*

### Formats de log:
- [ ] Bordures visuelles (╔═══╗)
- [ ] Emojis pour identification (📝🔗⏱️❌)
- [ ] Timestamps formatés
- [ ] Niveaux de sévérité clairs

---

## 🎯 Résultat attendu

Après les tests, vous devriez avoir:
- ✅ Logs structurés et lisibles
- ✅ Toutes les opérations tracées
- ✅ Exceptions bien gérées
- ✅ Performances mesurées
- ✅ Audit trail complet

**Temps total de test: ~15-20 minutes**

---

## 💡 Conseils

1. **Ouvrez deux fenêtres:**
   - Une pour Swagger UI
   - Une pour voir les logs en temps réel

2. **Testez dans l'ordre:**
   - Commencez par des opérations simples (GET)
   - Puis des opérations complexes (POST, PUT)
   - Terminez par les exceptions

3. **Variez les tests:**
   - Succès ET échecs
   - Opérations rapides ET lentes
   - Avec ET sans paramètres

4. **Capturez tout:**
   - Request Swagger
   - Response Swagger
   - Logs console

---

**Bon test! 🚀**
