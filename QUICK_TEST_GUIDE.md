# 🚀 Guide de Test Rapide - Atelier 9

## 📊 Étape 1: Charger les données de test

### Via MySQL Workbench / phpMyAdmin
1. Ouvrir MySQL Workbench
2. Se connecter à votre serveur MySQL
3. Ouvrir le fichier `TEST_DATA.sql`
4. Exécuter le script complet (Ctrl+Shift+Enter)

### Via ligne de commande
```bash
mysql -u root -p autoloc_db < TEST_DATA.sql
```

**Résultat attendu:**
- 3 agences
- 5 clients
- 6 véhicules
- 12 réservations
- 10 contrats
- 6 paiements

---

## 🧪 Étape 2: Démarrer l'application

```bash
cd c:\Users\yassi\Desktop\AUTO-LOC\autoLoc
.\mvnw.cmd spring-boot:run
```

Attendre le message: `Started AutoLocApplication in X seconds`

---

## 📝 Étape 3: Tests Swagger UI

Ouvrir: http://localhost:8081/api/swagger-ui.html

### Test 1: KW1 - Contrats par client ✅
1. Cliquer sur "Contrats" → `GET /api/contrats/client`
2. Try it out
3. Paramètres:
   - nom: `Dupont`
   - prenom: `Jean`
4. Execute
5. ✅ **Résultat attendu**: 3 contrats (480.00, 720.00, 600.00)

### Test 2: KW2 - Réservations client-véhicule ✅
1. Cliquer sur "Reservations" → `GET /api/reservations/client-vehicule`
2. Try it out
3. Paramètres:
   - clientId: `1`
   - vehiculeId: `1`
   - dateDebut: `2026-01-01`
   - dateFin: `2026-12-31`
4. Execute
5. ✅ **Résultat attendu**: 3 réservations de Jean (client 1) avec véhicule 1

### Test 3: KW3 - Agences avec contrats > montant ✅
1. Cliquer sur "Agences" → `GET /api/agences/contrats-montant`
2. Try it out
3. Paramètres:
   - montant: `500`
4. Execute
5. ✅ **Résultat attendu**: 2 agences (Agence Centre, Agence Nord)

### Test 4: JPQL1 - Véhicules disponibles ✅
1. Cliquer sur "Vehicules" → `GET /api/vehicules/disponibles`
2. Try it out
3. Paramètres:
   - ville: `Tunis`
   - categorie: `BERLINE`
   - dateDebut: `2026-12-25`
   - dateFin: `2026-12-30`
4. Execute
5. ✅ **Résultat attendu**: 2 véhicules (TUN-1234, TUN-5678)

### Test 5: JPQL2 - Chiffre d'affaires par agence ✅
1. Cliquer sur "Agences" → `GET /api/agences/chiffre-affaires`
2. Try it out
3. Execute
4. ✅ **Résultat attendu**: 
   - Agence Centre: 3,710.00 (ou similaire)
   - Agence Nord: 875.00
   - Agence Sud: 0.00

### Test 6: JPQL3 - Contrats à échéance ✅
1. Cliquer sur "Contrats" → `GET /api/contrats/echeance`
2. Try it out
3. Paramètres:
   - heures: `72` (3 jours)
4. Execute
5. ✅ **Résultat attendu**: Contrats arrivant à échéance selon la date actuelle

### Test 7: JPQL4 - Top 5 clients ✅
1. Cliquer sur "Clients" → `GET /api/clients/top5`
2. Try it out
3. Execute
4. ✅ **Résultat attendu**: 
   - 1er: Jean Dupont (4 réservations)
   - 2e: Sophie Martin (3 réservations)
   - 3e: Pierre Bernard (2 réservations)
   - 4e-5e: Marie Petit, Claire Robert (1 réservation chacun)

---

## 🔥 Tests Rapides via URL directe

Copier-coller ces URLs dans votre navigateur:

```
1. http://localhost:8081/api/contrats/client?nom=Dupont&prenom=Jean
2. http://localhost:8081/api/reservations/client-vehicule?clientId=1&vehiculeId=1&dateDebut=2026-01-01&dateFin=2026-12-31
3. http://localhost:8081/api/agences/contrats-montant?montant=500
4. http://localhost:8081/api/vehicules/disponibles?ville=Tunis&categorie=BERLINE&dateDebut=2026-12-25&dateFin=2026-12-30
5. http://localhost:8081/api/agences/chiffre-affaires
6. http://localhost:8081/api/contrats/echeance?heures=72
7. http://localhost:8081/api/clients/top5
```

---

## 📸 Captures d'écran - Checklist

Pour chaque test (7 au total):
- [ ] Swagger Request (paramètres remplis)
- [ ] Swagger Response (200 OK + données)

**Total**: 14 captures minimum

---

## 🐛 Dépannage

### Problème: Base de données introuvable
```sql
CREATE DATABASE IF NOT EXISTS autoloc_db;
USE autoloc_db;
```

### Problème: Erreur Foreign Key
```sql
SET FOREIGN_KEY_CHECKS = 0;
-- ... votre script ...
SET FOREIGN_KEY_CHECKS = 1;
```

### Problème: Aucune donnée retournée
1. Vérifier que les données sont bien en base:
```sql
SELECT COUNT(*) FROM client;
SELECT COUNT(*) FROM contrat;
```

2. Vérifier les dates dans vos tests (utiliser des dates futures)

### Problème: 500 Internal Server Error
- Regarder les logs de l'application
- Vérifier que toutes les relations sont bien configurées

---

## 📊 Données de Test - Résumé

### Clients (5)
- Jean Dupont (4 réservations) ⭐
- Sophie Martin (3 réservations)
- Pierre Bernard (2 réservations)
- Marie Petit (1 réservation)
- Claire Robert (1 réservation)

### Véhicules (6)
- **Tunis** (Agence Centre):
  - TUN-1234: Peugeot 308 (DISPONIBLE)
  - TUN-5678: Renault Megane (DISPONIBLE)
  - TUN-9012: Toyota Corolla (LOUE)
  
- **Bizerte** (Agence Nord):
  - BIZ-3456: VW Golf (DISPONIBLE)
  - BIZ-7890: Ford Focus (DISPONIBLE)
  
- **Sfax** (Agence Sud):
  - SFX-1111: Fiat 500 (MAINTENANCE)

### Contrats (10)
- Montants variés: 300€ à 720€
- Tous valides (valide = true)
- Liés à des réservations

---

## ✅ Validation Finale

Après tous les tests:
```
✓ 7 endpoints testés
✓ Toutes les requêtes retournent des données
✓ Codes HTTP 200 OK
✓ Réponses JSON valides
✓ Captures d'écran prises
```

**Temps estimé**: 15-20 minutes pour tous les tests

---

**Bon test! 🚀**
