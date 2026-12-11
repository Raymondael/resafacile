-- Épisode 10 : contrôles et promotion d'un administrateur.
-- À lancer dans MySQL Workbench (une requête à la fois : Ctrl+Entrée).

USE resafacile;

-- 1. Les comptes : la colonne mot_de_passe contient une empreinte BCrypt ($2a$10$...),
--    jamais le mot de passe en clair.
SELECT id, email, mot_de_passe, role FROM utilisateurs;

-- 2. Promouvoir un compte ADMIN. Volontairement à la main : aucune adresse de l'API
--    ne permet de se donner des droits à soi-même.
UPDATE utilisateurs SET role = 'ADMIN' WHERE email = 'admin@resafacile.dev';

-- 3. Vérifier
SELECT id, email, role FROM utilisateurs;
