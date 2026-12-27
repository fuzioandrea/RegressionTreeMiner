-- Elimina il database se esiste già (azzera tutto)
DROP DATABASE IF EXISTS MapDB;

-- Crea il database solo se non esiste
CREATE DATABASE IF NOT EXISTS MapDB;
USE MapDB;

-- ==========================================
-- SCRIPT DI CREAZIONE UTENTE E PERMESSI
-- ==========================================
-- Utilizziamo IF NOT EXISTS o gestiamo la creazione dell'utente in modo sicuro.
-- In MySQL standard, per evitare errori se l'utente esiste già, possiamo ricrearli o impostare la password:
CREATE USER IF NOT EXISTS 'MapUser'@'localhost' IDENTIFIED BY 'map';
ALTER USER 'MapUser'@'localhost' IDENTIFIED BY 'map';

GRANT SELECT, INSERT, UPDATE, DELETE ON MapDB.* TO 'MapUser'@'localhost';
FLUSH PRIVILEGES;

-- ==========================================
-- CREAZIONE E POPOLAMENTO TABELLA PRINCIPALE
-- ==========================================
CREATE TABLE MapDB.provaC(
    X varchar(10),
    Y float(5,2),
    C float(5,2)
);

INSERT INTO MapDB.provaC VALUES('A',2,1);
INSERT INTO MapDB.provaC VALUES('A',2,1);
INSERT INTO MapDB.provaC VALUES('A',1,1);
INSERT INTO MapDB.provaC VALUES('A',2,1);
INSERT INTO MapDB.provaC VALUES('A',5,1.5);
INSERT INTO MapDB.provaC VALUES('A',5,1.5);
INSERT INTO MapDB.provaC VALUES('A',6,1.5);
INSERT INTO MapDB.provaC VALUES('B',6,10);
INSERT INTO MapDB.provaC VALUES('A',6,1.5);
INSERT INTO MapDB.provaC VALUES('A',6,1.5);
INSERT INTO MapDB.provaC VALUES('B',10,10);
INSERT INTO MapDB.provaC VALUES('B',5,10);
INSERT INTO MapDB.provaC VALUES('B',12,10);
INSERT INTO MapDB.provaC VALUES('B',14,10);
INSERT INTO MapDB.provaC VALUES('A',1,1);
COMMIT;

-- ==========================================
-- TABELLE AGGIUNTIVE PER I CASI DI TEST
-- ==========================================
-- Test: Tabella con 0 tuple (Genera EmptySetException)
CREATE TABLE MapDB.tabella_vuota (
    X varchar(10),
    Y float(5,2),
    C float(5,2)
);

-- Test: Tabella con attributo target non numerico (Genera TrainingDataException)
CREATE TABLE MapDB.tabella_sbagliata (
    X varchar(10),
    Y float(5,2),
    C varchar(10)
);
INSERT INTO MapDB.tabella_sbagliata VALUES ('A', 2, 'Gatto');
COMMIT;