-- =====================================================
-- SCRIPT D'INSERTION DE DONNÉES DE TEST - ATELIER 9
-- Base de données: autoloc_db
-- Ce script ajoute uniquement des données (pas de suppression)
-- =====================================================

USE autoloc_db;

-- =====================================================
-- 1. AGENCES (3 agences)
-- =====================================================
INSERT INTO agence (nom, ville, adresse, telephone) VALUES
('Agence Centre', 'Tunis', '123 Avenue Habib Bourguiba', '71123456'),
('Agence Nord', 'Bizerte', '45 Rue de la Corniche', '72234567'),
('Agence Sud', 'Sfax', '78 Avenue Hedi Chaker', '74345678');

-- =====================================================
-- 2. CLIENTS (5 clients)
-- =====================================================
INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription) VALUES
('Dupont', 'Jean', 'jean.dupont@example.com', '0612345678', 'PM123456', '2026-01-15'),
('Martin', 'Sophie', 'sophie.martin@example.com', '0623456789', 'PM234567', '2026-02-20'),
('Bernard', 'Pierre', 'pierre.bernard@example.com', '0634567890', 'PM345678', '2026-03-10'),
('Petit', 'Marie', 'marie.petit@example.com', '0645678901', 'PM456789', '2026-04-05'),
('Robert', 'Claire', 'claire.robert@example.com', '0656789012', 'PM567890', '2026-05-12');

-- =====================================================
-- 3. EMPLOYÉS (3 employés)
-- =====================================================
-- Note: Remplacez les agence_id si vos agences ont d'autres IDs
INSERT INTO employe (nom, prenom, role, agence_id) VALUES
('Trabelsi', 'Ahmed', 'MANAGER', (SELECT id_agence FROM agence WHERE nom = 'Agence Centre')),
('Ben Ali', 'Fatma', 'AGENT', (SELECT id_agence FROM agence WHERE nom = 'Agence Centre')),
('Sassi', 'Mohamed', 'MANAGER', (SELECT id_agence FROM agence WHERE nom = 'Agence Nord'));

-- =====================================================
-- 4. VÉHICULES (6 véhicules)
-- =====================================================
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id) VALUES
('TUN-1234', 'Peugeot', '308', 'BERLINE', 120.00, 'DISPONIBLE', (SELECT id_agence FROM agence WHERE nom = 'Agence Centre')),
('TUN-5678', 'Renault', 'Megane', 'BERLINE', 100.00, 'DISPONIBLE', (SELECT id_agence FROM agence WHERE nom = 'Agence Centre')),
('TUN-9012', 'Toyota', 'Corolla', 'BERLINE', 110.00, 'LOUE', (SELECT id_agence FROM agence WHERE nom = 'Agence Centre')),
('BIZ-3456', 'Volkswagen', 'Golf', 'COMPACT', 90.00, 'DISPONIBLE', (SELECT id_agence FROM agence WHERE nom = 'Agence Nord')),
('BIZ-7890', 'Ford', 'Focus', 'COMPACT', 85.00, 'DISPONIBLE', (SELECT id_agence FROM agence WHERE nom = 'Agence Nord')),
('SFX-1111', 'Fiat', '500', 'ECONOMIQUE', 70.00, 'MAINTENANCE', (SELECT id_agence FROM agence WHERE nom = 'Agence Sud'));

-- =====================================================
-- 5. ÉQUIPEMENTS (4 équipements)
-- =====================================================
INSERT INTO equipement (libelle) VALUES
('GPS'),
('Climatisation'),
('Siège Bébé'),
('Bluetooth');

-- =====================================================
-- 6. ASSOCIATION VÉHICULE-ÉQUIPEMENT
-- =====================================================
INSERT INTO vehicule_equipements (vehicule_id_vehicule, equipements_id_equipement) 
SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-1234' AND e.libelle IN ('GPS', 'Climatisation', 'Bluetooth')

UNION ALL

SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-5678' AND e.libelle IN ('Climatisation', 'Bluetooth')

UNION ALL

SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'TUN-9012' AND e.libelle IN ('GPS', 'Climatisation', 'Siège Bébé')

UNION ALL

SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'BIZ-3456' AND e.libelle = 'Climatisation'

UNION ALL

SELECT v.id_vehicule, e.id_equipement
FROM vehicule v, equipement e
WHERE v.immatriculation = 'BIZ-7890' AND e.libelle IN ('Climatisation', 'Bluetooth');

-- =====================================================
-- 7. MAINTENANCES (2 maintenances)
-- =====================================================
INSERT INTO maintenance (date_debut, date_fin, description, vehicule_id) VALUES
('2026-11-01', '2026-11-05', 'Révision complète', (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SFX-1111')),
('2026-10-15', '2026-10-16', 'Changement pneus', (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-9012'));

-- =====================================================
-- 8. RÉSERVATIONS (12 réservations)
-- =====================================================
-- Réservations passées (TERMINEE)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id) VALUES
('2026-09-01', '2026-09-05', 'TERMINEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean')),
 
('2026-09-10', '2026-09-15', 'TERMINEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie')),
 
('2026-10-01', '2026-10-07', 'TERMINEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean')),

-- Réservations en cours (CONFIRMEE)
('2026-11-20', '2026-11-25', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-9012'), 
 (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie')),
 
('2026-11-25', '2026-11-30', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'BIZ-3456'), 
 (SELECT id_client FROM client WHERE nom = 'Bernard' AND prenom = 'Pierre')),

-- Réservations futures (CONFIRMEE)
('2026-12-10', '2026-12-15', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean')),
 
('2026-12-15', '2026-12-20', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Petit' AND prenom = 'Marie')),
 
('2026-12-20', '2026-12-25', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'BIZ-7890'), 
 (SELECT id_client FROM client WHERE nom = 'Robert' AND prenom = 'Claire')),

-- Réservations très proches (pour test échéance)
('2026-12-01', '2026-12-04', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Martin' AND prenom = 'Sophie')),
 
('2026-12-02', '2026-12-05', 'CONFIRMEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Dupont' AND prenom = 'Jean')),

-- Réservations annulées
('2026-11-01', '2026-11-05', 'ANNULEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-1234'), 
 (SELECT id_client FROM client WHERE nom = 'Bernard' AND prenom = 'Pierre')),
 
('2026-11-10', '2026-11-15', 'ANNULEE', 
 (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'TUN-5678'), 
 (SELECT id_client FROM client WHERE nom = 'Petit' AND prenom = 'Marie'));

-- =====================================================
-- 9. CONTRATS (10 contrats)
-- =====================================================
-- Contrats pour réservations passées
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-08-30', 480.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-1234' 
  AND c.nom = 'Dupont' AND c.prenom = 'Jean'
  AND r.date_debut = '2026-09-01';

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-09-08', 500.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-5678' 
  AND c.nom = 'Martin' AND c.prenom = 'Sophie'
  AND r.date_debut = '2026-09-10';

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-09-28', 720.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-1234' 
  AND c.nom = 'Dupont' AND c.prenom = 'Jean'
  AND r.date_debut = '2026-10-01';

-- Contrats pour réservations en cours
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-11-18', 550.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-9012' 
  AND c.nom = 'Martin' AND c.prenom = 'Sophie'
  AND r.date_debut = '2026-11-20';

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-11-23', 450.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'BIZ-3456' 
  AND c.nom = 'Bernard' AND c.prenom = 'Pierre'
  AND r.date_debut = '2026-11-25';

-- Contrats pour réservations futures
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-12-08', 600.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-1234' 
  AND c.nom = 'Dupont' AND c.prenom = 'Jean'
  AND r.date_debut = '2026-12-10';

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-12-13', 500.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-5678' 
  AND c.nom = 'Petit' AND c.prenom = 'Marie'
  AND r.date_debut = '2026-12-15';

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-12-18', 425.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'BIZ-7890' 
  AND c.nom = 'Robert' AND c.prenom = 'Claire'
  AND r.date_debut = '2026-12-20';

-- Contrats pour réservations à échéance proche
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-11-28', 360.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-1234' 
  AND c.nom = 'Martin' AND c.prenom = 'Sophie'
  AND r.date_debut = '2026-12-01';

INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) 
SELECT '2026-11-30', 300.00, true, r.id_reservation
FROM reservation r 
JOIN vehicule v ON r.vehicule_id = v.id_vehicule
JOIN client c ON r.client_id = c.id_client
WHERE v.immatriculation = 'TUN-5678' 
  AND c.nom = 'Dupont' AND c.prenom = 'Jean'
  AND r.date_debut = '2026-12-02';

-- =====================================================
-- 10. PAIEMENTS
-- =====================================================
INSERT INTO paiement (montant, date_paiement, mode_paiement, contrat_id)
SELECT 200.00, '2026-08-30', 'CARTE_BANCAIRE', c.id_contrat
FROM contrat c
JOIN reservation r ON c.reservation_id = r.id_reservation
WHERE r.date_debut = '2026-09-01' LIMIT 1;

INSERT INTO paiement (montant, date_paiement, mode_paiement, contrat_id)
SELECT 280.00, '2026-09-01', 'ESPECES', c.id_contrat
FROM contrat c
JOIN reservation r ON c.reservation_id = r.id_reservation
WHERE r.date_debut = '2026-09-01' LIMIT 1;

INSERT INTO paiement (montant, date_paiement, mode_paiement, contrat_id)
SELECT 500.00, '2026-09-08', 'CARTE_BANCAIRE', c.id_contrat
FROM contrat c
JOIN reservation r ON c.reservation_id = r.id_reservation
WHERE r.date_debut = '2026-09-10' LIMIT 1;

-- =====================================================
-- VÉRIFICATION
-- =====================================================
SELECT '=== DONNÉES AJOUTÉES AVEC SUCCÈS! ===' AS Info;

SELECT 'Nouvelles agences' AS Info, COUNT(*) AS Nombre FROM agence WHERE nom LIKE 'Agence%'
UNION ALL SELECT 'Nouveaux clients', COUNT(*) FROM client WHERE email LIKE '%@example.com'
UNION ALL SELECT 'Nouveaux véhicules', COUNT(*) FROM vehicule WHERE immatriculation LIKE 'TUN-%' OR immatriculation LIKE 'BIZ-%' OR immatriculation LIKE 'SFX-%'
UNION ALL SELECT 'Nouvelles réservations', COUNT(*) FROM reservation WHERE date_debut >= '2026-09-01'
UNION ALL SELECT 'Nouveaux contrats', COUNT(*) FROM contrat WHERE date_signature >= '2026-08-30';
