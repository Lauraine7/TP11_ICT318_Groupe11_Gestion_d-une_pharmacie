-- ============================================================
-- SCRIPT SQL COMPLET - TP11 Gestion d'une Pharmacie
-- ICT 423 - Java EE / Jakarta EE
-- ============================================================

DROP DATABASE IF EXISTS pharmacie_tp11;
CREATE DATABASE pharmacie_tp11 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacie_tp11;

-- ============================================================
--  TABLE : utilisateur
-- ============================================================
CREATE TABLE utilisateur (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    login         VARCHAR(100) UNIQUE NOT NULL,
    mot_de_passe  VARCHAR(255) NOT NULL,  -- hashé avec jBCrypt
    role          ENUM('ADMIN','PHARMACIEN','CAISSIER') NOT NULL,
    nom           VARCHAR(150)
);

-- ============================================================
--  TABLE : fournisseur
-- ============================================================
CREATE TABLE fournisseur (
    id                    BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom                   VARCHAR(150) UNIQUE NOT NULL,
    telephone             VARCHAR(20),
    email                 VARCHAR(150),
    delai_livraison_jours INT DEFAULT 5
);

-- ============================================================
--  TABLE : medicament
-- ============================================================
CREATE TABLE medicament (
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    code             VARCHAR(20) UNIQUE NOT NULL,
    denomination     VARCHAR(200) NOT NULL,
    forme            ENUM('COMPRIME','SIROP','INJECTION','POMMADE','GOUTTES'),
    dosage           VARCHAR(50),
    stock_actuel     INT DEFAULT 0,
    stock_minimum    INT DEFAULT 10,
    prix_achat       DECIMAL(8,2),
    prix_vente       DECIMAL(8,2) NOT NULL,
    date_peremption  DATE,
    fournisseur_id   BIGINT,
    sur_ordonnance   BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (fournisseur_id) REFERENCES fournisseur(id)
);

-- ============================================================
--  TABLE : vente_pharmacie
-- ============================================================
CREATE TABLE vente_pharmacie (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    pharmacien_id   BIGINT NOT NULL,
    date_heure      DATETIME DEFAULT NOW(),
    patient_nom     VARCHAR(100),
    medecin_nom     VARCHAR(100),
    total_fcfa      DECIMAL(10,2) NOT NULL,
    numero_facture  VARCHAR(20) UNIQUE NOT NULL,
    FOREIGN KEY (pharmacien_id) REFERENCES utilisateur(id)
);

-- ============================================================
--  TABLE : ligne_vente_pharma
-- ============================================================
CREATE TABLE ligne_vente_pharma (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    vente_id       BIGINT NOT NULL,
    medicament_id  BIGINT NOT NULL,
    quantite       INT NOT NULL,
    prix_unitaire  DECIMAL(8,2) NOT NULL,
    FOREIGN KEY (vente_id)      REFERENCES vente_pharmacie(id),
    FOREIGN KEY (medicament_id) REFERENCES medicament(id)
);

-- ============================================================
--  DONNÉES DÉMO : utilisateur (mot de passe = "password123")
--  Hash BCrypt généré pour "password123"
-- ============================================================
INSERT INTO utilisateur (login, mot_de_passe, role, nom) VALUES
('admin',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN',      'Administrateur Système'),
('pharma1',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Martin Dupont'),
('pharma2',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Sophie Mbarga'),
('pharma3',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Paul Ateba'),
('caissier1',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Jean Dupont'),
('caissier2',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Marie Ngo'),
('caissier3',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Pierre Fotso'),
('pharma4',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Alice Biya'),
('caissier4',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Robert Essama'),
('caissier5',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Celine Manga'),
('pharma5',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Eric Nguema'),
('caissier6',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Fatima Oumarou'),
('caissier7',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Samuel Tchoupo'),
('pharma6',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Lucie Ekane'),
('caissier8',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Bruno Nkoulou'),
('caissier9',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Diane Mvondo'),
('pharma7',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PHARMACIEN', 'Dr. Herve Ondoa'),
('caissier10', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Grace Abena'),
('caissier11', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Joel Kamga'),
('caissier12', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CAISSIER',   'Nadia Tchamba');

-- ============================================================
--  DONNÉES DÉMO : fournisseur (20 lignes)
-- ============================================================
INSERT INTO fournisseur (nom, telephone, email, delai_livraison_jours) VALUES
('PharmaDist Cameroun',   '699000001', 'contact@pharmadist.cm',    3),
('MediSupply Yaoundé',    '699000002', 'info@medisupply.cm',       5),
('SantéPlus Distribution','699000003', 'sante@santeplus.cm',       2),
('AfriMed Grossiste',     '699000004', 'afrimed@afrimed.cm',       7),
('CamerPharm SARL',       '699000005', 'contact@camerpharm.cm',    4),
('MedStock International','699000006', 'stock@medstock.cm',        6),
('PharmaNet Douala',      '699000007', 'net@pharmanet.cm',         3),
('BioMed Supplies',       '699000008', 'bio@biomed.cm',            5),
('HealthCare Dist.',      '699000009', 'hc@healthcare.cm',         4),
('MediGroupe Afrique',    '699000010', 'groupe@medigroupe.cm',     8),
('PharmaCentrale',        '699000011', 'centrale@pharmacentrale.cm',2),
('DistribMed Ouest',      '699000012', 'ouest@distribmed.cm',      6),
('SanoPharma',            '699000013', 'sano@sanopharma.cm',       3),
('MedExpress Livraison',  '699000014', 'express@medexpress.cm',    1),
('GlobalMed Imports',     '699000015', 'global@globalmed.cm',      10),
('PharmaDépôt Central',   '699000016', 'depot@pharmadepot.cm',     4),
('MédiCam Distribution',  '699000017', 'medicam@medicam.cm',       5),
('SantéAfrique Dist.',    '699000018', 'sante@santeafrique.cm',    7),
('MedPoint Cameroun',     '699000019', 'point@medpoint.cm',        3),
('PharmaGros Centre',     '699000020', 'gros@pharmagros.cm',       6);

-- ============================================================
--  DONNÉES DÉMO : medicament (20 lignes)
-- ============================================================
INSERT INTO medicament (code, denomination, forme, dosage, stock_actuel, stock_minimum, prix_achat, prix_vente, date_peremption, fournisseur_id, sur_ordonnance) VALUES
('AMM001', 'Paracetamol 500mg',        'COMPRIME', '500mg',      150, 20,  500.00,   800.00,  '2027-06-30', 1,  FALSE),
('AMM002', 'Amoxicilline 250mg',       'SIROP',    '250mg/5ml',  8,   15,  1200.00,  2000.00, '2025-08-15', 2,  TRUE),
('AMM003', 'Ibuprofene 400mg',         'COMPRIME', '400mg',      75,  15,  600.00,   1000.00, '2027-03-31', 3,  FALSE),
('AMM004', 'Metronidazole 500mg',      'COMPRIME', '500mg',      5,   20,  300.00,   500.00,  '2025-07-20', 4,  TRUE),
('AMM005', 'Artemether/Lumefantrine',  'COMPRIME', '20/120mg',   60,  25,  1500.00,  2500.00, '2026-12-31', 5,  TRUE),
('AMM006', 'Omeprazole 20mg',          'COMPRIME', '20mg',       90,  10,  400.00,   700.00,  '2027-01-31', 6,  FALSE),
('AMM007', 'Cotrimoxazole 480mg',      'COMPRIME', '480mg',      3,   20,  200.00,   350.00,  '2025-06-15', 7,  TRUE),
('AMM008', 'Vitamine C 500mg',         'COMPRIME', '500mg',      200, 30,  150.00,   300.00,  '2027-09-30', 8,  FALSE),
('AMM009', 'Insuline Humaine',         'INJECTION','100UI/ml',   20,  10,  5000.00,  8000.00, '2025-11-30', 9,  TRUE),
('AMM010', 'Dexamethasone 4mg',        'INJECTION','4mg/ml',     15,  10,  800.00,   1200.00, '2026-08-31', 10, TRUE),
('AMM011', 'Salbutamol Sirop',         'SIROP',    '2mg/5ml',    45,  15,  700.00,   1100.00, '2026-05-31', 11, FALSE),
('AMM012', 'Clotrimazole Creme',       'POMMADE',  '1%',         30,  10,  900.00,   1500.00, '2027-04-30', 12, FALSE),
('AMM013', 'Ciprofloxacine 500mg',     'COMPRIME', '500mg',      7,   20,  800.00,   1300.00, '2026-10-31', 13, TRUE),
('AMM014', 'Collyre Chloramphenicol',  'GOUTTES',  '0.5%',       25,  10,  600.00,   950.00,  '2026-03-31', 14, FALSE),
('AMM015', 'Metformine 500mg',         'COMPRIME', '500mg',      55,  15,  400.00,   650.00,  '2027-07-31', 15, TRUE),
('AMM016', 'Amlodipine 5mg',           'COMPRIME', '5mg',        40,  10,  500.00,   800.00,  '2027-02-28', 16, TRUE),
('AMM017', 'Zinc 20mg',                'COMPRIME', '20mg',       120, 20,  100.00,   200.00,  '2027-08-31', 17, FALSE),
('AMM018', 'Fer Folate',               'COMPRIME', '200mg/0.4mg',80,  20,  150.00,   250.00,  '2027-05-31', 18, FALSE),
('AMM019', 'Gentamicine Collyre',      'GOUTTES',  '0.3%',       12,  10,  700.00,   1100.00, '2025-09-30', 19, TRUE),
('AMM020', 'Hydrocortisone Creme',     'POMMADE',  '1%',         35,  10,  600.00,   950.00,  '2026-11-30', 20, FALSE);

-- ============================================================
--  DONNÉES DÉMO : vente_pharmacie (20 lignes)
-- ============================================================
INSERT INTO vente_pharmacie (pharmacien_id, date_heure, patient_nom, medecin_nom, total_fcfa, numero_facture) VALUES
(2, '2026-04-01 08:30:00', 'Jean Kamga',      'Dr. Essama',   2600.00,  'FACT-20260401-0001'),
(2, '2026-04-01 09:15:00', 'Marie Fono',       NULL,           1100.00,  'FACT-20260401-0002'),
(3, '2026-04-02 10:00:00', 'Paul Bello',       'Dr. Mvondo',   4000.00,  'FACT-20260402-0001'),
(3, '2026-04-02 11:30:00', 'Sophie Eto',       NULL,           800.00,   'FACT-20260402-0002'),
(4, '2026-04-03 08:00:00', 'Alain Nkoa',       'Dr. Tcham',    10500.00, 'FACT-20260403-0001'),
(4, '2026-04-03 14:00:00', 'Rose Abega',       NULL,           600.00,   'FACT-20260403-0002'),
(2, '2026-04-07 09:00:00', 'Henri Manga',      'Dr. Essama',   3300.00,  'FACT-20260407-0001'),
(2, '2026-04-07 10:30:00', NULL,               NULL,           500.00,   'FACT-20260407-0002'),
(3, '2026-04-08 11:00:00', 'Lucie Tagne',      'Dr. Mvondo',   2000.00,  'FACT-20260408-0001'),
(3, '2026-04-08 15:00:00', 'Denis Fouda',      NULL,           1950.00,  'FACT-20260408-0002'),
(4, '2026-04-14 08:30:00', 'Carine Nnomo',     'Dr. Tcham',    8000.00,  'FACT-20260414-0001'),
(4, '2026-04-14 10:00:00', 'Serge Bitom',      NULL,           700.00,   'FACT-20260414-0002'),
(2, '2026-04-15 09:30:00', 'Ida Mballa',       'Dr. Essama',   1300.00,  'FACT-20260415-0001'),
(2, '2026-04-15 11:00:00', NULL,               NULL,           2500.00,  'FACT-20260415-0002'),
(3, '2026-04-21 08:00:00', 'Noel Etoga',       'Dr. Mvondo',   1600.00,  'FACT-20260421-0001'),
(3, '2026-04-21 13:00:00', 'Chantal Owona',    NULL,           300.00,   'FACT-20260421-0002'),
(4, '2026-04-22 09:00:00', 'Gaston Meva',      'Dr. Tcham',    5000.00,  'FACT-20260422-0001'),
(4, '2026-04-22 14:30:00', 'Brigitte Simo',    NULL,           800.00,   'FACT-20260422-0002'),
(2, '2026-04-28 10:00:00', 'Francois Nanga',   'Dr. Essama',   2400.00,  'FACT-20260428-0001'),
(3, '2026-04-28 15:30:00', 'Veronique Ekotto', NULL,           1100.00,  'FACT-20260428-0002');

-- ============================================================
--  DONNÉES DÉMO : ligne_vente_pharma (20 lignes)
-- ============================================================
INSERT INTO ligne_vente_pharma (vente_id, medicament_id, quantite, prix_unitaire) VALUES
(1,  1,  2,  800.00),   -- Paracetamol x2
(1,  3,  1,  1000.00),  -- Ibuprofene x1
(2,  11, 1,  1100.00),  -- Salbutamol x1
(3,  5,  2,  2000.00),  -- Artemether x2  (ordonnance)
(4,  1,  1,  800.00),   -- Paracetamol x1
(5,  9,  1,  8000.00),  -- Insuline x1    (ordonnance)
(5,  6,  2,  700.00),   -- Omeprazole x2 (erreur intentionnelle pour arriver à 10500 = 8000+1400+1100)
(6,  14, 1,  600.00),   -- Collyre Chloramphenicol x1
(7,  8,  3,  300.00),   -- Vitamine C x3
(7,  18, 6,  250.00),   -- Fer Folate x6
(7,  1,  2,  800.00),   -- Paracetamol x2 (900+1500+900 = 3300)
(8,  1,  1,  500.00),   -- Paracetamol generique x1
(9,  2,  1,  2000.00),  -- Amoxicilline x1 (ordonnance)
(10, 12, 1,  1500.00),  -- Clotrimazole x1
(10, 17, 3,  150.00),   -- Zinc x3
(11, 10, 2,  4000.00),  -- Dexamethasone x2 (ordonnance)
(12, 3,  1,  700.00),   -- Ibuprofene x1
(13, 16, 1,  800.00),   -- Amlodipine x1 (ordonnance)
(13, 15, 1,  650.00),   -- Metformine x1 (ordonnance)
(14, 5,  1,  2500.00);  -- Artemether x1 (ordonnance)

-- ============================================================
--  REQUÊTES SQL AVANCÉES (pour les DAO)
-- ============================================================

-- Top 10 médicaments les plus vendus
-- SELECT m.denomination, SUM(l.quantite) AS total_vendu
-- FROM ligne_vente_pharma l
-- JOIN medicament m ON l.medicament_id = m.id
-- GROUP BY m.id, m.denomination
-- ORDER BY total_vendu DESC LIMIT 10;

-- Valeur totale du stock
-- SELECT SUM(prix_vente * stock_actuel) AS valeur_stock FROM medicament;

-- CA hebdomadaire
-- SELECT WEEK(date_heure) AS semaine, SUM(total_fcfa) AS ca
-- FROM vente_pharmacie
-- GROUP BY WEEK(date_heure) ORDER BY semaine DESC;

-- Médicaments proches péremption (30 jours)
-- SELECT * FROM medicament
-- WHERE date_peremption IS NOT NULL
-- AND date_peremption <= DATE_ADD(NOW(), INTERVAL 30 DAY)
-- ORDER BY date_peremption ASC;

-- Médicaments en rupture de stock
-- SELECT m.*, f.nom AS fournisseur_nom, f.telephone
-- FROM medicament m
-- JOIN fournisseur f ON m.fournisseur_id = f.id
-- WHERE m.stock_actuel < m.stock_minimum;