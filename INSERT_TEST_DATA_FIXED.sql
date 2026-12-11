-- =====================================================
-- SCRIPT D'INSERTION DE DONNÉES DE TEST - ATELIER 9
-- Base de données: autoloc_db
-- Version corrigée pour correspondre au schéma exact de la base
-- =====================================================

USE autoloc_db;

-- =====================================================
-- 1. ÉQUIPEMENTS (4 équipements)
-- =====================================================
INSERT INTO equipement (libelle) VALUES
('GPS'),
('Climatisation'),
('Siège Bébé'),
('Bluetooth');

-- =====================================================
-- 2. EMPLOYÉS (3 employés)
-- Note: agence_id_agence (pas agence_id)
-- =====================================================
INSERT INTO employe (nom, prenom, role, agence_id_agence) VALUES
('Trabelsi', 'Ahmed', 'MANAGER', 1),
('Ben Ali', 'Fatma', 'AGENT', 1),
('Sassi', 'Mohamed', 'MANAGER', 2);

-- =====================================================
-- 3. VÉHICULES (6 véhicules)
-- Note: agence_id_agence (pas agence_id)
-- =====================================================
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id_agence) VALUES
('TUN-1234', 'Peugeot', '308', 'BERLINE', 120.00, 'DISPONIBLE', 1),
('TUN-5678', 'Renault', 'Megane', 'BERLINE', 100.00, 'DISPONIBLE', 1),
('TUN-9012', 'Toyota', 'Corolla', 'BERLINE', 110.00, 'LOUE', 1),
('BIZ-3456', 'Volkswagen', 'Golf', 'CITADINE', 90.00, 'DISPONIBLE', 2),
('BIZ-7890', 'Ford', 'Focus', 'CITADINE', 85.00, 'DISPONIBLE', 2),
('SFX-1111', 'Fiat', '500', 'CITADINE', 70.00, 'MAINTENANCE', 3);

-- =====================================================
-- 4. MAINTENANCES (2 maintenances)
-- Note: vehicule_id_vehicule (pas vehicule_id)
-- =====================================================
INSERT INTO maintenance (date_debut, date_fin, description, vehicule_id_vehicule) VALUES
('2026-11-01', '2026-11-05', 'Révision complète', (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SFX-1111')),
('2026-10-15', '2026-10-16', 'Changement pneus', (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-9012'));

-- =====================================================
-- 5. RÉSERVATIONS (12 réservations)
-- Note: vehicule_id_vehicule, client_id_client (pas vehicule_id, client_id)
-- =====================================================

-- Réservations passées (TERMINEE)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client) VALUES
('2026-09-01', '2026-09-05', 'TERMINEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean')),
 
('2026-09-10', '2026-09-15', 'TERMINEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie')),
 
('2026-10-01', '2026-10-07', 'TERMINEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean'));

-- Réservations en cours (CONFIRMEE)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client) VALUES
('2026-11-20', '2026-11-25', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-9012'), 
 (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie')),
 
('2026-11-25', '2026-11-30', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'BIZ-3456'), 
 (SELECT id_client FROM client WHERE nom = 'Bernard' AND prenom = 'Pierre'));

-- Réservations futures (CONFIRMEE)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client) VALUES
('2026-12-10', '2026-12-15', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean')),
 
('2026-12-15', '2026-12-20', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Petit' AND prenom = 'Marie')),
 
('2026-12-20', '2026-12-25', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'BIZ-7890'), 
 (SELECT id_client FROM client WHERE nom = 'Robert' AND prenom = 'Claire'));

-- Réservations très proches (pour test échéance)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client) VALUES
('2026-12-01', '2026-12-04', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie')),
 
('2026-12-02', '2026-12-05', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean'));

-- Réservations annulées
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client) VALUES
('2026-11-01', '2026-11-05', 'ANNULEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Bernard' AND prenom = 'Pierre')),
 
('2026-11-10', '2026-11-15', 'ANNULEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Petit' AND prenom = 'Marie'));

-- =====================================================
-- 6. CONTRATS (10 contrats avec réservations associées)
-- Note: Contrat a une relation OneToOne bidirectionnelle avec Reservation
-- Il faut d'abord créer le contrat, puis mettre à jour la réservation
-- =====================================================

-- Contrat 1: Réservation Jean Dupont du 2026-09-01
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-08-30', 480.00, true);
SET @contrat1_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat1_id 
WHERE date_debut = '2026-09-01' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean');

-- Contrat 2: Réservation Sophie Martin du 2026-09-10
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-09-08', 500.00, true);
SET @contrat2_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat2_id 
WHERE date_debut = '2026-09-10' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie');

-- Contrat 3: Réservation Jean Dupont du 2026-10-01
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-09-28', 720.00, true);
SET @contrat3_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat3_id 
WHERE date_debut = '2026-10-01' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean');

-- Contrat 4: Réservation Sophie Martin du 2026-11-20
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-11-18', 550.00, true);
SET @contrat4_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat4_id 
WHERE date_debut = '2026-11-20' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-9012')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie');

-- Contrat 5: Réservation Pierre Bernard du 2026-11-25
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-11-23', 450.00, true);
SET @contrat5_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat5_id 
WHERE date_debut = '2026-11-25' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'BIZ-3456')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Bernard' AND prenom = 'Pierre');

-- Contrat 6: Réservation Jean Dupont du 2026-12-10
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-12-08', 600.00, true);
SET @contrat6_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat6_id 
WHERE date_debut = '2026-12-10' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean');

-- Contrat 7: Réservation Marie Petit du 2026-12-15
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-12-13', 500.00, true);
SET @contrat7_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat7_id 
WHERE date_debut = '2026-12-15' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Petit' AND prenom = 'Marie');

-- Contrat 8: Réservation Claire Robert du 2026-12-20
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-12-18', 425.00, true);
SET @contrat8_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat8_id 
WHERE date_debut = '2026-12-20' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'BIZ-7890')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Robert' AND prenom = 'Claire');

-- Contrat 9: Réservation Sophie Martin du 2026-12-01 (échéance proche)
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-11-28', 360.00, true);
SET @contrat9_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat9_id 
WHERE date_debut = '2026-12-01' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie');

-- Contrat 10: Réservation Jean Dupont du 2026-12-02 (échéance proche)
INSERT INTO contrat (date_signature, montant_total, valide) VALUES ('2026-11-30', 300.00, true);
SET @contrat10_id = LAST_INSERT_ID();
UPDATE reservation SET contrat_id_contrat = @contrat10_id 
WHERE date_debut = '2026-12-02' 
  AND vehicule_id_vehicule = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678')
  AND client_id_client = (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean');

-- =====================================================
-- 7. PAIEMENTS (quelques paiements)
-- Note: contrat_id_contrat (pas contrat_id)
-- =====================================================
INSERT INTO paiement (montant, date_paiement, mode_paiement, contrat_id_contrat) VALUES
(200.00, '2026-08-30', 'CARTE', @contrat1_id),
(280.00, '2026-09-01', 'ESPECES', @contrat1_id),
(500.00, '2026-09-08', 'CARTE', @contrat2_id),
(300.00, '2026-09-28', 'CARTE', @contrat3_id),
(420.00, '2026-10-01', 'VIREMENT', @contrat3_id),
(600.00, '2026-12-08', 'CARTE', @contrat6_id);

-- =====================================================
-- 8. ASSOCIATION VÉHICULE-ÉQUIPEMENT
-- Note: vehicules_id_vehicule, equipements_id_equipement
-- =====================================================
INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-1234' AND e.libelle = 'GPS';

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-1234' AND e.libelle = 'Climatisation';

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-1234' AND e.libelle = 'Bluetooth';

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-5678' AND e.libelle = 'Climatisation';

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-5678' AND e.libelle = 'Bluetooth';

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-9012' AND e.libelle IN ('GPS', 'Climatisation', 'Siège Bébé');

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'BIZ-3456' AND e.libelle = 'Climatisation';

INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'BIZ-7890' AND e.libelle IN ('Climatisation', 'Bluetooth');

-- =====================================================
-- VÉRIFICATION DES DONNÉES
-- =====================================================
SELECT '=== DONNÉES AJOUTÉES AVEC SUCCÈS! ===' AS Info;

SELECT 'Clients existants' AS Info, COUNT(*) AS Nombre FROM client
UNION ALL SELECT 'Agences existantes', COUNT(*) FROM agence
UNION ALL SELECT 'Véhicules ajoutés', COUNT(*) FROM vehicule
UNION ALL SELECT 'Équipements ajoutés', COUNT(*) FROM equipement
UNION ALL SELECT 'Réservations ajoutées', COUNT(*) FROM reservation
UNION ALL SELECT 'Contrats ajoutés', COUNT(*) FROM contrat
UNION ALL SELECT 'Paiements ajoutés', COUNT(*) FROM paiement
UNION ALL SELECT 'Maintenances ajoutées', COUNT(*) FROM maintenance;

-- Test rapide: Jean Dupont doit avoir 4 réservations
SELECT '=== TEST: Réservations de Jean Dupont ===' AS Info;
SELECT COUNT(*) as 'Nombre (devrait être 4)' 
FROM reservation r
JOIN client c ON r.client_id_client = c.id_client
WHERE c.nom = 'Dupont' AND c.prenom = 'Jean';
