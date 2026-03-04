CREATE TABLE IF NOT EXISTS owner
(
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  first_name VARCHAR(255) NOT NULL,
  last_name VARCHAR(255) NOT NULL,
  email VARCHAR(255)
);



//old version trying a different one
/*
CREATE TABLE IF NOT EXISTS horse
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(4095),
    date_of_birth DATE NOT NULL,
    sex ENUM('MALE', 'FEMALE') NOT NULL,
    owner_id BIGINT,
    mother_id BIGINT,
    father_id BIGINT,

    CONSTRAINT fk_owner FOREIGN KEY (owner_id) REFERENCES owner(id),
    CONSTRAINT fk_mother FOREIGN KEY (mother_id) REFERENCES horse(id),
    CONSTRAINT fk_father FOREIGN KEY (father_id) REFERENCES horse(id)
);

 */

/*
-- Tabelle horse
CREATE TABLE IF NOT EXISTS horse
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(4095),
    date_of_birth DATE NOT NULL,
    sex VARCHAR(10) NOT NULL,
    CONSTRAINT chk_sex CHECK (sex IN ('MALE','FEMALE')), -- Validierung
    owner_id BIGINT,
    mother_id BIGINT,
    father_id BIGINT,
    CONSTRAINT fk_owner FOREIGN KEY (owner_id) REFERENCES owner(id)
);

-- Self-referencing foreign keys separat hinzufügen
ALTER TABLE horse ADD CONSTRAINT fk_mother FOREIGN KEY (mother_id) REFERENCES horse(id);
ALTER TABLE horse ADD CONSTRAINT fk_father FOREIGN KEY (father_id) REFERENCES horse(id);

 */

-- Tabelle horse
CREATE TABLE IF NOT EXISTS horse
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   VARCHAR(4095),
    date_of_birth DATE         NOT NULL,
    sex           VARCHAR(10)  NOT NULL,
    owner_id      BIGINT,
    mother_id     BIGINT,
    father_id     BIGINT,
    CONSTRAINT chk_sex CHECK (sex IN ('MALE', 'FEMALE')),
    -- Foreign Key zum Besitzer (owner)
    CONSTRAINT fk_owner FOREIGN KEY (owner_id) REFERENCES owner (id)
        ON DELETE SET NULL -- Optional: Wenn ein Owner gelöscht wird, wird owner_id bei Pferden auf NULL gesetzt
);


-- Self-referencing foreign keys (Eltern) separat hinzufügen
-- HIER WAR DER FEHLER: "IF NOT EXISTS" wurde hinzugefügt, um Abstürze beim Neustart zu verhindern.
ALTER TABLE horse
    ADD CONSTRAINT IF NOT EXISTS fk_mother FOREIGN KEY (mother_id) REFERENCES horse (id)
        ON DELETE SET NULL; -- Optional: Wenn die Mutter gelöscht wird, wird mother_id auf NULL gesetzt

ALTER TABLE horse
    ADD CONSTRAINT IF NOT EXISTS fk_father FOREIGN KEY (father_id) REFERENCES horse (id)
        ON DELETE SET NULL; -- Optional: Wenn der Vater gelöscht wird, wird father_id auf NULL gesetzt