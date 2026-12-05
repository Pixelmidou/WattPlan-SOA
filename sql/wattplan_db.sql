-- ============================================================================
--  WattPlan - Schéma et données de la base SQLite
--  Faculté des Sciences de Sfax - LSI3 - Architecture SOA et services web
--  Binôme : Mohamed Khabou & Yassine Lamouchi (2026-2027)
-- ============================================================================
--  SQLite est une base embarquée : tout tient dans un seul fichier,
--  sans serveur à installer. Ce fichier est un DOCUMENT DE RÉFÉRENCE.
--
--  En pratique vous n'avez RIEN à exécuter :
--    - Hibernate crée les tables au premier lancement (hbm2ddl.auto=update) ;
--    - la classe DonneesDemo insère les données de test si la base est vide.
--
--  Ce script sert à :
--    1. comprendre le schéma sans lire le code Java ;
--    2. recréer la base à la main si besoin (DB Browser for SQLite,
--       sqlite3, ou l'outil "Database" intégré à IntelliJ IDEA) ;
--    3. vérifier les données sans passer par l'application.
--
--  Pour repartir de zéro : supprimer le fichier wattplan.db puis relancer.
-- ============================================================================

PRAGMA foreign_keys = ON;

-- ---------------------------------------------------------------------------
-- 1. Table foyer
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS foyer (
    id    INTEGER PRIMARY KEY AUTOINCREMENT,
    nom   VARCHAR(80) NOT NULL,
    ville VARCHAR(80)
);

-- ---------------------------------------------------------------------------
-- 2. Table appareil (foyer_id -> foyer.id)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS appareil (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    nom           VARCHAR(80) NOT NULL,
    puissanceW    DOUBLE      NOT NULL,
    quantite      INT         NOT NULL DEFAULT 1,
    heuresParJour DOUBLE      NOT NULL DEFAULT 0,
    priorite      INT         NOT NULL DEFAULT 1,
    foyer_id      BIGINT      NOT NULL REFERENCES foyer (id)
);

-- ---------------------------------------------------------------------------
-- 3. Table source_secours (une seule source par foyer)
--    BATTERIE : reserveMaxKwh et reserveActuelle sont en kWh.
--    GROUPE   : reserveActuelle est un pourcentage (0-100) et le réservoir
--               est décrit par capaciteReservoirLitres / consommationLitresHeure.
--    AUCUNE   : tous les champs techniques valent 0.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS source_secours (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    type                    VARCHAR(10) NOT NULL,
    reserveMaxKwh           DOUBLE      NOT NULL DEFAULT 0,
    reserveActuelle         DOUBLE      NOT NULL DEFAULT 0,
    rendementPourcent       DOUBLE      NOT NULL DEFAULT 100,
    capaciteReservoirLitres DOUBLE,
    consommationLitresHeure DOUBLE,
    puissanceSourceKw       DOUBLE      NOT NULL DEFAULT 0,
    foyer_id                BIGINT      NOT NULL REFERENCES foyer (id)
);

-- ---------------------------------------------------------------------------
-- 4. Table journal_coupure
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS journal_coupure (
    id                    INTEGER PRIMARY KEY AUTOINCREMENT,
    dateCoupure           DATE         NOT NULL,
    heureDebut            TIME         NOT NULL,
    quartier              VARCHAR(80)  NOT NULL,
    dureeMinutes          INT          NOT NULL,
    reprisesDansJournee   INT          NOT NULL DEFAULT 0,
    commentaire           VARCHAR(255),
    foyer_id              BIGINT       NOT NULL REFERENCES foyer (id)
);

-- ===========================================================================
--  DONNÉES DE TEST (fictives) — insérées automatiquement par DonneesDemo
-- ===========================================================================

INSERT INTO foyer (nom, ville) VALUES
    ('Famille Khabou',   'Sfax'),
    ('Famille Lamouchi', 'Sfax'),
    ('Famille Trabelsi', 'Sfax');

-- --- Foyer 1 : batterie de 5 kWh, réserve 4,2 kWh ---
INSERT INTO appareil (nom, puissanceW, quantite, heuresParJour, priorite, foyer_id) VALUES
    ('Réfrigérateur',    150,  1, 24, 1, 1),
    ('Éclairage LED',     10,  6,  5, 1, 1),
    ('Ventilateur',       45,  2,  8, 2, 1),
    ('Box internet',      12,  1, 24, 2, 1),
    ('Téléviseur',        90,  1,  4, 3, 1),
    ('Machine à laver', 2000,  1,  1, 3, 1);

-- --- Foyer 2 : groupe électrogène, réservoir 20 L à 80 % ---
INSERT INTO appareil (nom, puissanceW, quantite, heuresParJour, priorite, foyer_id) VALUES
    ('Réfrigérateur',  200,  1, 24, 1, 2),
    ('Pompe à eau',    750,  1,  2, 1, 2),
    ('Climatiseur',   1200,  1,  6, 2, 2),
    ('Fer à repasser', 1000, 1,  1, 3, 2);

-- --- Foyer 3 : aucune source de secours ---
INSERT INTO appareil (nom, puissanceW, quantite, heuresParJour, priorite, foyer_id) VALUES
    ('Réfrigérateur', 120, 1, 24, 1, 3),
    ('Ventilateur',    60, 1,  8, 2, 3),
    ('Téléviseur',     80, 1,  5, 3, 3);

INSERT INTO source_secours
    (type, reserveMaxKwh, reserveActuelle, rendementPourcent,
     capaciteReservoirLitres, consommationLitresHeure, puissanceSourceKw, foyer_id)
VALUES
    ('BATTERIE', 5.0, 4.2, 92,   NULL, NULL, 1.2, 1),
    ('GROUPE',   0,   80,  100,  20.0, 1.5,  3.0, 2),
    ('AUCUNE',   0,   0,   100,  NULL, NULL, 0,   3);

INSERT INTO journal_coupure
    (dateCoupure, heureDebut, quartier, dureeMinutes, reprisesDansJournee, commentaire, foyer_id)
VALUES
    ('2026-11-18', '07:00:00', 'Sahloul',      120, 2, 'Deux heures le matin après une reprise.', 1),
    ('2026-11-19', '18:30:00', 'Sahloul',      180, 1, 'Coupure du soir.', 1),
    ('2026-11-19', '14:00:00', 'Sakiet Ezzit', 240, 0, NULL, 2),
    ('2026-11-20', '09:15:00', 'Sakiet Ezzit',  90, 3, 'Trois reprises très courtes.', 2),
    ('2026-11-21', '20:00:00', 'El Ain',       150, 1, 'Pas de source de secours.', 3),
    ('2026-11-22', '12:00:00', 'Sahloul',       60, 4, 'Quatre coupures courtes à midi.', 1);

-- Vérification rapide
SELECT 'foyers' AS table_nom, COUNT(*) AS lignes FROM foyer
UNION ALL SELECT 'appareils', COUNT(*) FROM appareil
UNION ALL SELECT 'sources',   COUNT(*) FROM source_secours
UNION ALL SELECT 'coupures',  COUNT(*) FROM journal_coupure;
