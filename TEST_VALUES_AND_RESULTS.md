# 🧪 Test Values and Expected Results - Atelier 9

## Based on INSERT_TEST_DATA_FIXED.sql

---

## 📊 JPQL2: Chiffre d'affaires par agence

### Endpoint:
```
GET http://localhost:8081/api/agences/chiffre-affaires
```

### Parameters:
**Aucun paramètre requis** ✅

### Expected Result:
```json
[
  {
    "idAgence": 1,
    "nomAgence": "Agence Centre",
    "ville": "Tunis",
    "chiffreAffaires": 3510.00
  },
  {
    "idAgence": 2,
    "nomAgence": "Agence Nord",
    "ville": "Bizerte",
    "chiffreAffaires": 875.00
  }
]
```

### Calculation Details:
**Agence Centre (Tunis)** - 8 contrats:
- Contrat 1: 480.00 (TUN-1234)
- Contrat 2: 500.00 (TUN-5678)
- Contrat 3: 720.00 (TUN-1234)
- Contrat 4: 550.00 (TUN-9012)
- Contrat 6: 600.00 (TUN-1234)
- Contrat 7: 500.00 (TUN-5678)
- Contrat 9: 360.00 (TUN-1234)
- Contrat 10: 300.00 (TUN-5678)
**Total: 4,010.00**

**Agence Nord (Bizerte)** - 2 contrats:
- Contrat 5: 450.00 (BIZ-3456)
- Contrat 8: 425.00 (BIZ-7890)
**Total: 875.00**

**Agence Sud (Sfax)**: 0 contrats (véhicule en maintenance)

---

## ⏰ JPQL3: Contrats arrivant à échéance sous N heures

### Endpoint:
```
GET http://localhost:8081/api/contrats/echeance?heures={heures}
```

### Test Case 1: Échéance sous 72 heures (3 jours)
```
GET http://localhost:8081/api/contrats/echeance?heures=72
```

**Expected Result:** 
Dépend de la date actuelle (2026-12-11 selon votre contexte)

Contrats avec date de fin proche:
- Contrat 9: Réservation se termine le **2026-12-04** (PASSÉ - ne devrait pas apparaître)
- Contrat 10: Réservation se termine le **2026-12-05** (PASSÉ - ne devrait pas apparaître)
- Contrat 6: Réservation se termine le **2026-12-15** (dans 4 jours = 96h)
- Contrat 7: Réservation se termine le **2026-12-20** (dans 9 jours)

**Si aujourd'hui est le 2026-12-11:**
- Avec `heures=72` (3 jours) → Aucun résultat (le plus proche est à 96h)
- Avec `heures=120` (5 jours) → 1 contrat (ID 6, montant 600.00, échéance 2026-12-15)
- Avec `heures=240` (10 jours) → 2 contrats (ID 6 et 7)

### Test Case 2: Échéance sous 240 heures (10 jours)
```
GET http://localhost:8081/api/contrats/echeance?heures=240
```

**Expected Result:**
```json
[
  {
    "idContrat": 6,
    "dateSignature": "2026-12-08",
    "montantTotal": 600.00,
    "valide": true,
    "reservationId": <id_reservation>,
    "dateFinReservation": "2026-12-15"
  },
  {
    "idContrat": 7,
    "dateSignature": "2026-12-13",
    "montantTotal": 500.00,
    "valide": true,
    "reservationId": <id_reservation>,
    "dateFinReservation": "2026-12-20"
  }
]
```

### Test Case 3: Échéance sous 1000 heures (tout voir)
```
GET http://localhost:8081/api/contrats/echeance?heures=1000
```

**Expected Result:** Tous les contrats futurs et en cours (IDs: 4, 5, 6, 7, 8)

---

## 🏆 JPQL4: Top 5 clients par nombre de réservations

### Endpoint:
```
GET http://localhost:8081/api/clients/top5
```

### Parameters:
**Aucun paramètre requis** ✅

### Expected Result:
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
  },
  {
    "idClient": 3,
    "nom": "Bernard",
    "prenom": "Pierre",
    "email": "pierre.bernard@example.com",
    "nombreReservations": 2
  },
  {
    "idClient": 4,
    "nom": "Petit",
    "prenom": "Marie",
    "email": "marie.petit@example.com",
    "nombreReservations": 2
  },
  {
    "idClient": 5,
    "nom": "Robert",
    "prenom": "Claire",
    "email": "claire.robert@example.com",
    "nombreReservations": 1
  }
]
```

### Calculation Details:

**1. Jean Dupont** - 4 réservations:
- 2026-09-01 → 2026-09-05 (TERMINEE)
- 2026-10-01 → 2026-10-07 (TERMINEE)
- 2026-12-10 → 2026-12-15 (CONFIRMEE)
- 2026-12-02 → 2026-12-05 (CONFIRMEE)

**2. Sophie Martin** - 3 réservations:
- 2026-09-10 → 2026-09-15 (TERMINEE)
- 2026-11-20 → 2026-11-25 (CONFIRMEE)
- 2026-12-01 → 2026-12-04 (CONFIRMEE)

**3. Pierre Bernard** - 2 réservations:
- 2026-11-25 → 2026-11-30 (CONFIRMEE)
- 2026-11-01 → 2026-11-05 (ANNULEE)

**4. Marie Petit** - 2 réservations:
- 2026-12-15 → 2026-12-20 (CONFIRMEE)
- 2026-11-10 → 2026-11-15 (ANNULEE)

**5. Claire Robert** - 1 réservation:
- 2026-12-20 → 2026-12-25 (CONFIRMEE)

---

## 🎯 Quick Test Commands (Copy-Paste in Browser)

### JPQL2 - Chiffre d'affaires:
```
http://localhost:8081/api/agences/chiffre-affaires
```

### JPQL3 - Contrats échéance (3 jours):
```
http://localhost:8081/api/contrats/echeance?heures=72
```

### JPQL3 - Contrats échéance (10 jours):
```
http://localhost:8081/api/contrats/echeance?heures=240
```

### JPQL4 - Top 5 clients:
```
http://localhost:8081/api/clients/top5
```

---

## 📸 Swagger UI Test Steps

### For JPQL2 (Chiffre d'affaires):
1. Open Swagger: `http://localhost:8081/api/swagger-ui.html`
2. Find **Agences** section
3. Click on `GET /api/agences/chiffre-affaires`
4. Click **Try it out**
5. Click **Execute**
6. ✅ Check response shows 2 agences with correct totals

### For JPQL3 (Contrats échéance):
1. Find **Contrats** section
2. Click on `GET /api/contrats/echeance`
3. Click **Try it out**
4. Enter `heures`: `240` (10 days)
5. Click **Execute**
6. ✅ Check response shows contrats with dates close to today

### For JPQL4 (Top 5 clients):
1. Find **Clients** section
2. Click on `GET /api/clients/top5`
3. Click **Try it out**
4. Click **Execute**
5. ✅ Check Jean Dupont is #1 with 4 reservations

---

## 🐛 Troubleshooting

### JPQL2 returns empty []
**Cause:** No contrats with valid reservations
**Fix:** Verify contrats are linked to reservations:
```sql
SELECT c.id_contrat, c.montant_total, r.id_reservation 
FROM contrat c 
LEFT JOIN reservation r ON c.id_contrat = r.contrat_id_contrat;
```

### JPQL3 returns empty []
**Cause:** No contrats with future dates
**Solution:** 
- Use larger `heures` value (e.g., 1000)
- Or check current server date matches test data dates

### JPQL4 returns clients with 0 reservations
**Cause:** Service implementation might not filter correctly
**Expected:** Should show all 5 clients with counts (0 to 4)

---

## ✅ Success Criteria

| Endpoint | Status Code | Response Check |
|----------|-------------|----------------|
| JPQL2 | 200 OK | Array with 2 agences, Agence Centre > Agence Nord |
| JPQL3 | 200 OK | Array with contrats, ordered by date ASC |
| JPQL4 | 200 OK | Array with 5 clients, Jean Dupont first (4 reservations) |

---

**All endpoints are ready to test! Good luck! 🚀**
