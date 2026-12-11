-- Épisode 9 : contrôles à lancer dans MySQL Workbench (une requête à la fois : Ctrl+Entrée).

USE resafacile;

-- 1. Les trois tables
SHOW TABLES;

-- 2. La structure de reservations : client_id et salle_id, avec leurs clés étrangères
SHOW CREATE TABLE reservations;

-- 3. La table clients n'a PAS de colonne « reservations » : @OneToMany(mappedBy) n'ajoute rien
DESCRIBE clients;

-- 4. Les réservations avec le nom du client et de la salle (une jointure, comme @EntityGraph)
SELECT r.id, c.nom AS client, s.nom AS salle, r.debut, r.fin, r.motif
FROM reservations r
JOIN clients c ON c.id = r.client_id
JOIN salles s ON s.id = r.salle_id
ORDER BY r.debut;
