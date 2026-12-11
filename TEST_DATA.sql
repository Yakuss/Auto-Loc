-- =====================================================
-- SCRIPT DE DONNÉES DE TEST - ATELIER 9
-- Base de données: autoloc_db
-- =====================================================

USE autoloc_db;

-- Nettoyer les données existantes (dans l'ordre des dépendances)
-- Désactiver temporairement les vérifications de clés étrangères
SET FOREIGN_KEY_CHECKS = 0;

-- Supprimer toutes les données des tables
DELETE FROM paiement;
DELETE FROM contrat;
DELETE FROM maintenance;
DELETE FROM reservation;
DELETE FROM vehicule_equipements;
DELETE FROM equipement;
DELETE FROM vehicule;
DELETE FROM employe;
DELETE FROM client;
DELETE FROM agence;

-- Réinitialiser les compteurs AUTO_INCREMENT
ALTER TABLE paiement AUTO_INCREMENT = 1;
ALTER TABLE contrat AUTO_INCREMENT = 1;
ALTER TABLE maintenance AUTO_INCREMENT = 1;
ALTER TABLE reservation AUTO_INCREMENT = 1;
ALTER TABLE equipement AUTO_INCREMENT = 1;
ALTER TABLE vehicule AUTO_INCREMENT = 1;
ALTER TABLE employe AUTO_INCREMENT = 1;
ALTER TABLE client AUTO_INCREMENT = 1;
ALTER TABLE agence AUTO_INCREMENT = 1;

-- Réactiver les vérifications de clés étrangères
SET FOREIGN_KEY_CHECKS = 1;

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
INSERT INTO employe (nom, prenom, role, agence_id) VALUES
('Trabelsi', 'Ahmed', 'MANAGER', 1),
('Ben Ali', 'Fatma', 'AGENT', 1),
('Sassi', 'Mohamed', 'MANAGER', 2);

-- =====================================================
-- 4. VÉHICULES (6 véhicules)
-- =====================================================
INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id) VALUES
('TUN-1234', 'Peugeot', '308', 'BERLINE', 120.00, 'DISPONIBLE', 1),
('TUN-5678', 'Renault', 'Megane', 'BERLINE', 100.00, 'DISPONIBLE', 1),
('TUN-9012', 'Toyota', 'Corolla', 'BERLINE', 110.00, 'LOUE', 1),
('BIZ-3456', 'Volkswagen', 'Golf', 'COMPACT', 90.00, 'DISPONIBLE', 2),
('BIZ-7890', 'Ford', 'Focus', 'COMPACT', 85.00, 'DISPONIBLE', 2),
('SFX-1111', 'Fiat', '500', 'ECONOMIQUE', 70.00, 'MAINTENANCE', 3);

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
INSERT INTO vehicule_equipements (vehicule_id_vehicule, equipements_id_equipement) VALUES
(1, 1), (1, 2), (1, 4),  -- TUN-1234: GPS, Clim, Bluetooth
(2, 2), (2, 4),          -- TUN-5678: Clim, Bluetooth
(3, 1), (3, 2), (3, 3),  -- TUN-9012: GPS, Clim, Siège Bébé
(4, 2),                  -- BIZ-3456: Clim
(5, 2), (5, 4);          -- BIZ-7890: Clim, Bluetooth

-- =====================================================
-- 7. MAINTENANCES (2 maintenances)
-- =====================================================
INSERT INTO maintenance (date_debut, date_fin, description, vehicule_id) VALUES
('2026-11-01', '2026-11-05', 'Révision complète', 6),
('2026-10-15', '2026-10-16', 'Changement pneus', 3);

-- =====================================================
-- 8. RÉSERVATIONS (12 réservations pour tester les requêtes)
-- =====================================================
-- Réservations passées (TERMINEE)
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id, client_id) VALUES
('2026-09-01', '2026-09-05', 'TERMINEE', 1, 1),  -- Jean Dupont
('2026-09-10', '2026-09-15', 'TERMINEE', 2, 2),  -- Sophie Martin
('2026-10-01', '2026-10-07', 'TERMINEE', 1, 1),  -- Jean Dupont

-- Réservations en cours (CONFIRMEE)
('2026-11-20', '2026-11-25', 'CONFIRMEE', 3, 2),  -- Sophie Martin
('2026-11-25', '2026-11-30', 'CONFIRMEE', 4, 3),  -- Pierre Bernard

-- Réservations futures (CONFIRMEE)
('2026-12-10', '2026-12-15', 'CONFIRMEE', 1, 1),  -- Jean Dupont
('2026-12-15', '2026-12-20', 'CONFIRMEE', 2, 4),  -- Marie Petit
('2026-12-20', '2026-12-25', 'CONFIRMEE', 5, 5),  -- Claire Robert

-- Réservations très proches (pour test échéance)
('2026-12-01', '2026-12-04', 'CONFIRMEE', 1, 2),  -- Sophie Martin (échéance proche)
('2026-12-02', '2026-12-05', 'CONFIRMEE', 2, 1),  -- Jean Dupont (échéance proche)

-- Réservations annulées
('2026-11-01', '2026-11-05', 'ANNULEE', 1, 3),    -- Pierre Bernard
('2026-11-10', '2026-11-15', 'ANNULEE', 2, 4);   -- Marie Petit

-- =====================================================
-- 9. CONTRATS (10 contrats avec différents montants)
-- =====================================================
-- Contrats pour réservations passées
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id) VALUES
('2026-08-30', 480.00, true, 1),   -- Réservation 1 (Jean: 4 jours * 120)
('2026-09-08', 500.00, true, 2),   -- Réservation 2 (Sophie: 5 jours * 100)
('2026-09-28', 720.00, true, 3),   -- Réservation 3 (Jean: 6 jours * 120)

-- Contrats pour réservations en cours
('2026-11-18', 550.00, true, 4),   -- Réservation 4 (Sophie: 5 jours * 110)
('2026-11-23', 450.00, true, 5),   -- Réservation 5 (Pierre: 5 jours * 90)

-- Contrats pour réservations futures
('2026-12-08', 600.00, true, 6),   -- Réservation 6 (Jean: 5 jours * 120)
('2026-12-13', 500.00, true, 7),   -- Réservation 7 (Marie: 5 jours * 100)
('2026-12-18', 425.00, true, 8),   -- Réservation 8 (Claire: 5 jours * 85)

-- Contrats pour réservations à échéance proche
('2026-11-28', 360.00, true, 9),   -- Réservation 9 (Sophie: 3 jours * 120)
('2026-11-30', 300.00, true, 10);  -- Réservation 10 (Jean: 3 jours * 100)

-- =====================================================
-- 10. PAIEMENTS (quelques paiements pour les contrats)
-- =====================================================
INSERT INTO paiement (montant, date_paiement, mode_paiement, contrat_id) VALUES
-- Contrat 1 (480.00)
(200.00, '2026-08-30', 'CARTE_BANCAIRE', 1),
(280.00, '2026-09-01', 'ESPECES', 1),

-- Contrat 2 (500.00)
(500.00, '2026-09-08', 'CARTE_BANCAIRE', 2),

-- Contrat 3 (720.00)
(300.00, '2026-09-28', 'CARTE_BANCAIRE', 3),
(420.00, '2026-10-01', 'VIREMENT', 3),

-- Contrat 6 (600.00)
(600.00, '2026-12-08', 'CARTE_BANCAIRE', 6);

-- =====================================================
-- VÉRIFICATION DES DONNÉES
-- =====================================================
SELECT '=== STATISTIQUES ===' AS Info;
SELECT 'Agences' AS Table_Name, COUNT(*) AS Nombre FROM agence
UNION ALL SELECT 'Clients', COUNT(*) FROM client
UNION ALL SELECT 'Employés', COUNT(*) FROM employe
UNION ALL SELECT 'Véhicules', COUNT(*) FROM vehicule
UNION ALL SELECT 'Équipements', COUNT(*) FROM equipement
UNION ALL SELECT 'Réservations', COUNT(*) FROM reservation
UNION ALL SELECT 'Contrats', COUNT(*) FROM contrat
UNION ALL SELECT 'Paiements', COUNT(*) FROM paiement
UNION ALL SELECT 'Maintenances', COUNT(*) FROM maintenance;

-- =====================================================
-- TESTS RAPIDES DES REQUÊTES
-- =====================================================
SELECT '\n=== TEST KW1: Contrats de Jean Dupont ===' AS Info;
SELECT c.id_contrat, c.montant_total, r.date_debut, r.date_fin
FROM contrat c
JOIN reservation r ON c.reservation_id = r.id_reservation
JOIN client cl ON r.client_id = cl.id_client
WHERE cl.nom = 'Dupont' AND cl.prenom = 'Jean';

SELECT '\n=== TEST JPQL2: Chiffre affaires par agence ===' AS Info;
SELECT a.nom, a.ville, SUM(c.montant_total) AS CA
FROM agence a
JOIN vehicule v ON v.agence_id = a.id_agence
JOIN reservation r ON r.vehicule_id = v.id_vehicule
JOIN contrat c ON c.reservation_id = r.id_reservation
WHERE c.valide = true
GROUP BY a.id_agence, a.nom, a.ville
ORDER BY CA DESC;

SELECT '\n=== TEST JPQL4: Top clients ===' AS Info;
SELECT cl.nom, cl.prenom, COUNT(r.id_reservation) AS nb_reservations
FROM client cl
LEFT JOIN reservation r ON r.client_id = cl.id_client
GROUP BY cl.id_client, cl.nom, cl.prenom
ORDER BY nb_reservations DESC
LIMIT 5;

SELECT '\n=== Données chargées avec succès! ===' AS Info;
