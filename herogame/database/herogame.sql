CREATE DATABASE IF NOT EXISTS HeroGame;
USE HeroGame;

DROP TABLE IF EXISTS Player;
DROP TABLE IF EXISTS National;

CREATE TABLE National (
    NationalId INT AUTO_INCREMENT PRIMARY KEY,
    NationalName VARCHAR(100) NOT NULL
);

CREATE TABLE Player (
    PlayerId INT AUTO_INCREMENT PRIMARY KEY,
    NationalId INT NOT NULL,
    PlayerName VARCHAR(100) NOT NULL,
    HighScore INT NOT NULL,
    `Level` INT NOT NULL,
    FOREIGN KEY (NationalId) REFERENCES National(NationalId)
);

INSERT INTO National (NationalName)
VALUES ('Vietnam'),
       ('USA'),
       ('Japan');

INSERT INTO Player (NationalId, PlayerName, HighScore, `Level`)
VALUES (1, 'Player 1', 100, 2),
       (2, 'Player 2', 1050, 10),
       (3, 'Player 3', 200, 5);
