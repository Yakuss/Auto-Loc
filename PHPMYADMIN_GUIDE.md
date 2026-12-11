# 🚀 Guide d'utilisation TEST_DATA.sql avec phpMyAdmin (XAMPP)

## ✅ Prérequis
- XAMPP installé
- MySQL et Apache démarrés dans XAMPP Control Panel

---

## 📋 Méthode 1: Import via phpMyAdmin (Recommandé)

### Étape 1: Démarrer XAMPP
1. Ouvrir **XAMPP Control Panel**
2. Cliquer sur **Start** pour MySQL
3. Cliquer sur **Start** pour Apache (si besoin d'accéder à phpMyAdmin)
4. Vérifier que les deux sont en état **Running** (vert)

### Étape 2: Accéder à phpMyAdmin
1. Ouvrir votre navigateur
2. Aller à: `http://localhost/phpmyadmin`
3. Se connecter (par défaut: utilisateur `root`, pas de mot de passe)

### Étape 3: Sélectionner/Créer la base de données
1. Dans le panneau de gauche, chercher **`autoloc_db`**
2. **Si elle n'existe pas:**
   - Cliquer sur l'onglet **Bases de données** en haut
   - Dans "Créer une base de données", taper: `autoloc_db`
   - Choisir l'interclassement: `utf8mb4_general_ci`
   - Cliquer sur **Créer**
3. **Si elle existe déjà:**
   - Cliquer simplement sur `autoloc_db` dans le panneau de gauche

### Étape 4: Importer le fichier SQL
1. Une fois dans la base `autoloc_db`, cliquer sur l'onglet **Importer** en haut
2. Cliquer sur **Choisir un fichier** (ou **Browse**)
3. Naviguer vers: `c:\Users\yassi\Desktop\AUTO-LOC\autoLoc\TEST_DATA.sql`
4. Sélectionner le fichier
5. **Ne rien changer d'autre** dans les options
6. Faire défiler vers le bas
7. Cliquer sur **Exécuter** (ou **Go**)

### Étape 5: Vérifier l'import
Vous devriez voir un message vert: **"Import réussi"** ou **"Import successful"**

Le script affiche automatiquement:
```
=== STATISTIQUES ===
Agences: 3
Clients: 5
Employés: 3
Véhicules: 6
Équipements: 4
Réservations: 12
Contrats: 10
Paiements: 6
Maintenances: 2
```

### Étape 6: Explorer les données
1. Cliquer sur `autoloc_db` dans le panneau de gauche
2. Cliquer sur une table (ex: `client`, `vehicule`, `reservation`)
3. Cliquer sur l'onglet **Parcourir** pour voir les données

---

## 📋 Méthode 2: Copier-Coller le SQL (Alternative)

### Si l'import de fichier ne fonctionne pas:

1. Ouvrir `TEST_DATA.sql` dans un éditeur de texte
2. **Sélectionner tout le contenu** (Ctrl+A)
3. **Copier** (Ctrl+C)
4. Dans phpMyAdmin, sélectionner la base `autoloc_db`
5. Cliquer sur l'onglet **SQL** en haut
6. **Coller** le contenu dans la zone de texte (Ctrl+V)
7. Cliquer sur **Exécuter** en bas à droite

---

## 📋 Méthode 3: Via ligne de commande MySQL (Avancé)

### Si vous préférez la ligne de commande:

1. Ouvrir **Invite de commandes** (CMD)
2. Naviguer vers le dossier MySQL de XAMPP:
```cmd
cd C:\xampp\mysql\bin
```

3. Se connecter à MySQL:
```cmd
mysql -u root
```

4. Créer la base de données (si nécessaire):
```sql
CREATE DATABASE IF NOT EXISTS autoloc_db;
USE autoloc_db;
```

5. Exécuter le script:
```sql
source c:\Users\yassi\Desktop\AUTO-LOC\autoLoc\TEST_DATA.sql
```

Ou en une seule commande depuis CMD:
```cmd
C:\xampp\mysql\bin\mysql -u root autoloc_db < "c:\Users\yassi\Desktop\AUTO-LOC\autoLoc\TEST_DATA.sql"
```

---

## ✅ Vérification Rapide

### Après l'import, vérifier les données dans phpMyAdmin:

1. Sélectionner `autoloc_db`
2. Cliquer sur l'onglet **SQL**
3. Exécuter ces requêtes de vérification:

**Vérifier les clients:**
```sql
SELECT * FROM client;
```
✅ Vous devriez voir 5 clients (Jean Dupont, Sophie Martin, etc.)

**Vérifier les réservations:**
```sql
SELECT COUNT(*) as total FROM reservation;
```
✅ Résultat: 12 réservations

**Vérifier les contrats:**
```sql
SELECT COUNT(*) as total FROM contrat WHERE valide = true;
```
✅ Résultat: 10 contrats valides

**Vérifier les véhicules:**
```sql
SELECT immatriculation, marque, modele, statut FROM vehicule;
```
✅ Vous devriez voir 6 véhicules (TUN-1234, TUN-5678, etc.)

---

## 🐛 Dépannage

### Problème 1: "Erreur lors de l'importation"
**Solution:**
- Vérifier que MySQL est démarré dans XAMPP
- Vérifier que la base `autoloc_db` existe
- Essayer la Méthode 2 (copier-coller)

### Problème 2: "Table already exists"
**Solution:**
Le script nettoie automatiquement les données avec `TRUNCATE`. Si erreur:
1. Supprimer toutes les tables manuellement
2. Ou supprimer la base et la recréer:
```sql
DROP DATABASE IF EXISTS autoloc_db;
CREATE DATABASE autoloc_db;
USE autoloc_db;
```
3. Puis réimporter le script

### Problème 3: "Foreign key constraint fails"
**Solution:**
Le script désactive temporairement les contraintes:
```sql
SET FOREIGN_KEY_CHECKS = 0;
-- ... insertions ...
SET FOREIGN_KEY_CHECKS = 1;
```
Si problème persiste, exécuter ces lignes avant l'import.

### Problème 4: "Access denied for user 'root'"
**Solution:**
- Vérifier que vous utilisez le bon utilisateur (par défaut: `root`)
- Vérifier le mot de passe (par défaut XAMPP: pas de mot de passe)
- Dans phpMyAdmin, aller dans Accueil → Privilèges pour vérifier

---

## 🎯 Prochaines étapes après l'import

1. ✅ Données importées
2. 🚀 Démarrer l'application Spring Boot:
```cmd
cd c:\Users\yassi\Desktop\AUTO-LOC\autoLoc
.\mvnw.cmd spring-boot:run
```

3. 🧪 Tester via Swagger UI:
```
http://localhost:8081/api/swagger-ui.html
```

4. 📸 Faire les captures d'écran pour chaque endpoint

---

## 📊 Données de Test - Résumé

Après l'import, vous aurez:

**🏢 3 Agences:**
- Agence Centre (Tunis) - ID: 1
- Agence Nord (Bizerte) - ID: 2
- Agence Sud (Sfax) - ID: 3

**👤 5 Clients:**
- Jean Dupont (4 réservations) ⭐
- Sophie Martin (3 réservations)
- Pierre Bernard (2 réservations)
- Marie Petit (1 réservation)
- Claire Robert (1 réservation)

**🚗 6 Véhicules:**
- TUN-1234: Peugeot 308 (DISPONIBLE)
- TUN-5678: Renault Megane (DISPONIBLE)
- TUN-9012: Toyota Corolla (LOUE)
- BIZ-3456: VW Golf (DISPONIBLE)
- BIZ-7890: Ford Focus (DISPONIBLE)
- SFX-1111: Fiat 500 (MAINTENANCE)

**📋 12 Réservations** (passées, en cours, futures, annulées)

**📄 10 Contrats** (montants de 300€ à 720€)

---

## 💡 Conseils

✅ **Toujours démarrer MySQL avant d'importer**
✅ **Utiliser phpMyAdmin pour visualiser les données facilement**
✅ **Le script est idempotent: vous pouvez le réexécuter sans problème**
✅ **Les données sont réalistes pour tester tous les cas**

---

**Besoin d'aide?** Les données de test sont conçues pour tester tous les endpoints d'Atelier 9! 🚀
