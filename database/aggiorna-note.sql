-- Aggiunge il campo note a un database creato con una versione precedente di schema.sql.
-- Da eseguire una volta sola, collegati con l'utente officina_app sul database officina.
-- Su un database nuovo non serve: schema.sql contiene gia' la colonna.

ALTER TABLE ingresso ADD COLUMN IF NOT EXISTS note VARCHAR(1000);
