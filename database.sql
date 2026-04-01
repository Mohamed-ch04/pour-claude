-- ================================================
-- CareerBoost — Schéma de la base de données MySQL
-- ================================================

CREATE DATABASE IF NOT EXISTS emploi_platform
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE emploi_platform;

-- Table utilisateurs
CREATE TABLE IF NOT EXISTS users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nom             VARCHAR(100) NOT NULL,
    prenom          VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe    VARCHAR(255) NOT NULL,
    telephone       VARCHAR(20),
    adresse         VARCHAR(255),
    formation       VARCHAR(200),
    niveau_etude    VARCHAR(50),
    date_creation   DATETIME DEFAULT CURRENT_TIMESTAMP,
    date_modif      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table CV
CREATE TABLE IF NOT EXISTS cv (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT NOT NULL,
    titre               VARCHAR(200) NOT NULL,
    resume              TEXT,
    competences         TEXT,
    experiences         TEXT,
    formations          TEXT,
    langues             TEXT,
    loisirs             TEXT,
    date_creation       DATE NOT NULL,
    date_modification   DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table compétences (liées à un CV)
CREATE TABLE IF NOT EXISTS competences (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    cv_id       INT NOT NULL,
    nom         VARCHAR(100) NOT NULL,
    niveau      VARCHAR(50),
    categorie   VARCHAR(100),
    FOREIGN KEY (cv_id) REFERENCES cv(id) ON DELETE CASCADE
);

-- Table offres d'emploi
CREATE TABLE IF NOT EXISTS offres (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    titre                   VARCHAR(200) NOT NULL,
    entreprise              VARCHAR(200) NOT NULL,
    description             TEXT,
    competences_requises    TEXT,
    lieu                    VARCHAR(150),
    type_contrat            VARCHAR(50),
    salaire                 VARCHAR(100),
    date_publication        DATE,
    date_expiration         DATE,
    active                  BOOLEAN DEFAULT TRUE
);

-- Table de liaison CV ↔ Offres (candidatures)
CREATE TABLE IF NOT EXISTS cv_offre (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    cv_id               INT NOT NULL,
    offre_id            INT NOT NULL,
    date_candidature    DATE NOT NULL,
    statut              VARCHAR(50) DEFAULT 'En attente',
    UNIQUE KEY unique_candidature (cv_id, offre_id),
    FOREIGN KEY (cv_id)    REFERENCES cv(id)     ON DELETE CASCADE,
    FOREIGN KEY (offre_id) REFERENCES offres(id) ON DELETE CASCADE
);

-- ================================================
-- Données de test
-- ================================================

INSERT INTO offres (titre, entreprise, description, competences_requises, lieu, type_contrat, salaire)
VALUES
('Développeur Java Junior', 'TechTunisia SARL', 'Rejoignez notre équipe pour développer des applications Java/Spring Boot.', 'Java, Spring Boot, MySQL, Git', 'Tunis', 'CDI', '1200-1500 DT/mois'),
('Stage Développeur JavaFX', 'Sofrecom Tunisie', 'Stage de fin d'études en développement desktop JavaFX avec base de données.', 'Java, JavaFX, SQL', 'Lac, Tunis', 'Stage', '400-500 DT/mois'),
('Data Analyst Junior', 'Orange Tunisie', 'Analyse de données, dashboards, rapports décisionnels.', 'Python, SQL, Power BI, Excel', 'El Ghazala', 'CDI', '1300 DT/mois'),
('Développeur Full Stack', 'Vermeg', 'Développement web full stack sur projets bancaires internationaux.', 'Java, Angular, Spring, REST API', 'La Marsa, Tunis', 'CDI', '1800-2500 DT/mois'),
('Ingénieur DevOps', 'Telnet Holding', 'Mise en place CI/CD, gestion infrastructure cloud.', 'Docker, Kubernetes, Jenkins, Linux', 'Tunis', 'CDI', '2000-2800 DT/mois');
