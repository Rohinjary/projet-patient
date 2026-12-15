\set ON_ERROR_STOP on

BEGIN;

CREATE TABLE etablissement (
    id  SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL
);

CREATE TABLE medecin (
    id             SERIAL PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    utilisateur_id INT NOT NULL UNIQUE REFERENCES utilisateur(id)
);

CREATE TABLE medicament (
    id  SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL
);

CREATE TABLE consultation (
    id                   SERIAL PRIMARY KEY,
    patient_id           INT NOT NULL REFERENCES patient(id) ON DELETE CASCADE,
    medecin_id           INT NOT NULL REFERENCES medecin(id),
    etablissement_id     INT NOT NULL REFERENCES etablissement(id),
    date_heure           TIMESTAMP NOT NULL,
    temperature          NUMERIC(5,1),
    pouls                INT,
    tension_systolique   INT,
    tension_diastolique  INT,
    poids                NUMERIC(5,1)
);

CREATE TABLE prescription (
    id               SERIAL PRIMARY KEY,
    consultation_id  INT NOT NULL REFERENCES consultation(id) ON DELETE CASCADE,
    medicament_id    INT NOT NULL REFERENCES medicament(id),
    prises_par_jour  INT NOT NULL CHECK (prises_par_jour > 0),
    duree_jours      INT NOT NULL CHECK (duree_jours > 0)
);

-- Données fictives de démonstration.
WITH etablissements AS (
    INSERT INTO etablissement (nom)
    VALUES ('CHU de démonstration'), ('Clinique de démonstration')
    RETURNING id, nom
),
docteur AS (
    INSERT INTO medecin (nom, prenom, utilisateur_id)
    SELECT 'Rabe', 'Andry', id
    FROM utilisateur
    WHERE login = 'docteur' AND role = 'medecin'
    RETURNING id
),
medicaments AS (
    INSERT INTO medicament (nom)
    VALUES ('Paracétamol'), ('Ibuprofène'), ('Amoxicilline'),
           ('Cétirizine'), ('Oméprazole'), ('Vitamine C')
    RETURNING id, nom
),
consultation_test AS (
    INSERT INTO consultation (
        patient_id, medecin_id, etablissement_id, date_heure,
        temperature, pouls, tension_systolique, tension_diastolique, poids
    )
    SELECT patient.id, docteur.id, etablissements.id, TIMESTAMP '2026-01-15 09:30:00',
           37.2, 76, 120, 80, 68.5
    FROM patient
    JOIN utilisateur ON utilisateur.patient_id = patient.id AND utilisateur.login = 'rakoto'
    CROSS JOIN docteur
    CROSS JOIN etablissements
    WHERE etablissements.nom = 'CHU de démonstration'
    RETURNING id
)
INSERT INTO prescription (consultation_id, medicament_id, prises_par_jour, duree_jours)
SELECT consultation_test.id, medicaments.id, exemples.prises, exemples.duree
FROM consultation_test
CROSS JOIN (VALUES ('Paracétamol', 3, 3), ('Vitamine C', 1, 5)) AS exemples(nom, prises, duree)
JOIN medicaments ON medicaments.nom = exemples.nom;

COMMIT;
