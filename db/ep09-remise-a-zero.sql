-- Épisode 9 : remise à zéro entre deux prises.
--
-- Depuis l'épisode 9, la table reservations pointe vers clients et salles
-- (clés étrangères) : MySQL refuse un TRUNCATE de clients tant qu'elles sont actives.
-- On les suspend le temps de vider, puis on les réactive.
-- À lancer APRÈS un premier démarrage de l'épisode 9 (les tables doivent exister).

USE resafacile;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE reservations;
TRUNCATE TABLE salles;
TRUNCATE TABLE clients;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO clients (nom, email, telephone) VALUES
    ('Arnaud Dupont', 'arnaud@email.com', '2402543669'),
    ('Toto Daokou', 'toto@gmail.com', '22822556699');

-- Les salles sont créées en direct avec Bruno (requêtes 01 et 02).
