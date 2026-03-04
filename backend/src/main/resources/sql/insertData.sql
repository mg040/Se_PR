-- Testdaten bereinigen (erst Pferde, dann Besitzer, wegen Foreign Key)
-- (Dieser Teil ist jetzt überflüssig, da clearData.sql das Aufräumen übernimmt,
-- aber er schadet auch nicht, falls das Skript einzeln ausgeführt wird)
UPDATE horse SET owner_id = NULL WHERE id < 0;
UPDATE horse SET mother_id = NULL WHERE id < 0;
UPDATE horse SET father_id = NULL WHERE id < 0;
DELETE FROM horse WHERE id < 0;
DELETE FROM owner WHERE id < 0;

-- 1. Den Besitzer (Owner) anlegen
INSERT INTO owner (id, first_name, last_name, email)
VALUES
    (-1, 'Marti', 'G', 'marti.g@gmail.com'),
    (-2, 'Sarah', 'S', 'sarah.S@gmail.com'),
    (-3, 'Lara', 'L', 'Lara.L@gmail.com'),
    (-4, 'Tamara', 'T', 'Tamara.T@gmail.com'),
    (-5, 'Hafti', 'H', null),
    (-6, 'Horst', 'Lichter', 'NurBaresIstRares.01@gmail.com'),
    (-7, 'Michael', 'Niavarani', null),
    (-8, 'Klaus ', 'Eckel', 'Klaus.Eckel@gmail.com'),
    (-9, 'Victor', 'Gernot', 'Victorrrr.GerNOT@gmail.com'),
    (-10, 'Andreas', 'Gabalier', 'schlechteMusik.aufdie1@gmail.com');


-- 2. Pferd (Sabrina) MIT Besitzer
INSERT INTO horse (id, name, description, date_of_birth, sex, owner_id)
VALUES (-2, 'Sabrina', 'Martis neues Pferd', '2019-05-10', 'FEMALE', -1);

-- 3. Pferde (Horse) OHNE Besitzer
INSERT INTO horse (id, name, description, date_of_birth, sex)
VALUES
    (-1, 'Wendy', 'The famous one!', '2012-12-12', 'FEMALE'),
    -- KORRIGIERTE DATEN:
    (-3, 'Rainbow', 'Dash', '1986-09-15', 'FEMALE'),
    (-4, 'Fluttershy', 'huehot', '1986-09-15', 'FEMALE'),
    (-5, 'Pinkie', 'Pie', '1986-09-15', 'FEMALE'),
    (-6, 'Apple', 'Jack', '1986-09-15', 'FEMALE'),
    (-7, 'Rarity', 'bestServedmediumRare', '1986-09-15', 'FEMALE'),
    (-8, 'Giant', 'Horse', '2000-01-01', 'MALE'),
    (-9, 'tiny', 'horse', '2015-02-15', 'MALE'),
    (-10, 'Medium', 'horse', '2020-02-02', 'MALE'),
    (-11, 'Twilight', 'Sparkle', '1986-09-15', 'FEMALE');


-- 4. Beziehungen (Eltern) per UPDATE setzen
UPDATE horse SET mother_id = -1, father_id = -8 WHERE id = -10;