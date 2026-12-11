-- Épisode 10 : remise à zéro entre deux prises.
-- À lancer APRÈS un premier démarrage de l'épisode 10 (la table utilisateurs doit exister).

USE resafacile;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE utilisateurs;
TRUNCATE TABLE reservations;
TRUNCATE TABLE salles;
TRUNCATE TABLE clients;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO clients (nom, email, telephone) VALUES
    ('Arnaud Dupont', 'arnaud@email.com', '2402543669'),
    ('Toto Daokou', 'toto@gmail.com', '22822556699');

INSERT INTO salles (nom, capacite) VALUES
    ('Salle Atlantique', 12),
    ('Salle Kilimandjaro', 6);

INSERT INTO reservations (client_id, salle_id, debut, fin, motif) VALUES
    (1, 1, '2027-03-15 09:00:00', '2027-03-15 11:00:00', 'Réunion d''équipe');

-- Les utilisateurs sont créés en direct avec Bruno (/auth/register).
