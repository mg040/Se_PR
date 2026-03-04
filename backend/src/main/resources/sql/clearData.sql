/*
DELETE FROM horse;
DELETE FROM owner;

 */

UPDATE horse SET mother_id = NULL;
UPDATE horse SET father_id = NULL;
DELETE FROM horse;
DELETE FROM owner;