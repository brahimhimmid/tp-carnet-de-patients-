-- Première version du schéma. Une migration appliquée n'est JAMAIS modifiée : on en ajoute une nouvelle (V2, V3...).
CREATE TABLE patient (
    id             uuid         PRIMARY KEY,
    nom            varchar(100) NOT NULL,
    prenom         varchar(100) NOT NULL,
    telephone      varchar(10)  NOT NULL UNIQUE,
    date_naissance date         NOT NULL
);
