-- EETAC Escape: esquema de la BBDD (MariaDB)
-- Nom de taula = nom de la classe del model, nom de columna = nom de l'atribut
-- (es el que espera el QueryHelper de edu.upc.dsa.db.orm).
--
-- Carregar:  mariadb -h127.0.0.1 -uuserDB -p dsaDB < db/schema.sql

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS GameSession;
DROP TABLE IF EXISTS InventoryItem;
DROP TABLE IF EXISTS Hint;
DROP TABLE IF EXISTS Level;
DROP TABLE IF EXISTS Item;
DROP TABLE IF EXISTS User;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE User (
    id           VARCHAR(64)  NOT NULL PRIMARY KEY,
    username     VARCHAR(100) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    email        VARCHAR(255),
    ects         INT          NOT NULL DEFAULT 0,
    nivellActual INT          NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Item (
    id         VARCHAR(64)  NOT NULL PRIMARY KEY,
    nom        VARCHAR(100) NOT NULL,
    descripcio VARCHAR(255),
    preu       INT          NOT NULL DEFAULT 0,
    tipus      VARCHAR(20)  NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Level (
    id             VARCHAR(64)  NOT NULL PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    assignatura    VARCHAR(50),
    ordre          INT          NOT NULL UNIQUE,
    recompensaEcts INT          NOT NULL DEFAULT 0,
    -- Sense FK: el nivell EG apunta a FRAG_EG, que (encara) no existeix com a Item
    fragmentId     VARCHAR(64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Hint (
    id      VARCHAR(64)  NOT NULL PRIMARY KEY,
    levelId VARCHAR(64)  NOT NULL,
    text    VARCHAR(255) NOT NULL,
    cost    INT          NOT NULL DEFAULT 0,
    FOREIGN KEY (levelId) REFERENCES Level(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE InventoryItem (
    id        VARCHAR(64) NOT NULL PRIMARY KEY,
    userId    VARCHAR(64) NOT NULL,
    itemId    VARCHAR(64) NOT NULL,
    quantitat INT         NOT NULL DEFAULT 1,
    UNIQUE (userId, itemId),
    FOREIGN KEY (userId) REFERENCES User(id) ON DELETE CASCADE,
    FOREIGN KEY (itemId) REFERENCES Item(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE GameSession (
    id           VARCHAR(64) NOT NULL PRIMARY KEY,
    userId       VARCHAR(64) NOT NULL,
    errors       INT         NOT NULL DEFAULT 0,
    completat    BOOLEAN     NOT NULL DEFAULT FALSE,
    puntuacio    INT         NOT NULL DEFAULT 0,
    tempsEmprat  INT         NOT NULL DEFAULT 0,
    data         VARCHAR(50),
    pistesUsades INT         NOT NULL DEFAULT 0,
    FOREIGN KEY (userId) REFERENCES User(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Dades inicials (les mateixes que GameManagerImpl.initialize())
INSERT INTO Item (id, nom, descripcio, preu, tipus) VALUES
    ('FRAG_MV',   'Blueprint MV',   'Fragment de la assignatura MV',   0, 'FRAGMENT'),
    ('FRAG_CESA', 'Blueprint CESA', 'Fragment de la assignatura CESA', 0, 'FRAGMENT'),
    ('FRAG_INFO', 'Blueprint INFO', 'Fragment de la assignatura INFO', 0, 'FRAGMENT'),
    ('FRAG_ERM',  'Blueprint ERM',  'Fragment de la assignatura ERM',  0, 'FRAGMENT'),
    ('FRAG_ER',   'Blueprint ER',   'Fragment de la assignatura ER',   0, 'FRAGMENT'),
    ('CAFE',  'Cafe',              'Cafe per recuperar energies',             5,  'BOTIGA'),
    ('PISTA', 'Pista extra',       'Pista addicional per a qualsevol nivell', 10, 'BOTIGA'),
    ('CASC',  'Casc de proteccio', 'Casc per al nivell ERM',                  15, 'BOTIGA');

INSERT INTO Level (id, nom, assignatura, ordre, recompensaEcts, fragmentId) VALUES
    ('MV',   'Mecanica de vol',                          'MV',   1, 10, 'FRAG_MV'),
    ('CESA', 'CESA',                                     'CESA', 2, 10, 'FRAG_CESA'),
    ('INFO', 'Informatica',                              'INFO', 3, 10, 'FRAG_INFO'),
    ('ERM',  'Estructures i Resistencia dels Materials', 'ERM',  4, 10, 'FRAG_ERM'),
    ('ER',   'Emissors i Receptors',                     'ER',   5, 10, 'FRAG_ER'),
    ('EG',   'Expressio Grafica',                        'EG',   6, 20, 'FRAG_EG');

INSERT INTO Hint (id, levelId, text, cost) VALUES
    ('H1', 'MV',   'Pensa en la sustentacio', 2),
    ('H2', 'CESA', 'Comprova els senyals',    2),
    ('H3', 'INFO', 'Revisa el codi',          2),
    ('H4', 'ERM',  'Mira les forces',         2),
    ('H5', 'ER',   'Comprova la frequencia',  2);

INSERT INTO User (id, username, password, email, ects, nivellActual) VALUES
    ('admin', 'admin', '1234', 'admin@eetac.upc.edu', 100, 1);
