-- Dati di esempio per provare l'applicazione (facoltativo)
-- Da eseguire dopo schema.sql.

INSERT INTO proprietario (nome, cognome, telefono, email) VALUES
    ('Mario', 'Rossi', '3331234567', 'mario.rossi@email.it'),
    ('Laura', 'Bianchi', '3479876543', NULL),
    ('Giuseppe', 'Verdi', '3405551234', 'g.verdi@email.it');

INSERT INTO veicolo (targa, proprietario_id) VALUES
    ('AB123CD', 1),
    ('EF456GH', 2),
    ('IL789MN', 3);

-- AB123CD: un vecchio ingresso gia' ritirato e uno in corso
INSERT INTO ingresso (veicolo_id, stato, data_ingresso, data_inizio_lavorazione, data_fine_lavorazione, data_ritiro, note) VALUES
    (1, 'RITIRATO', '2026-11-03 08:30', '2026-11-03 10:00', '2026-11-04 17:00', '2026-11-05 09:15',
        'Tagliando: cambio olio e filtro olio, controllo freni'),
    (1, 'IN_LAVORAZIONE', CURRENT_DATE + TIME '08:15', CURRENT_DATE + TIME '09:30', NULL, NULL,
        'Rumore dalla ruota anteriore destra: sostituzione cuscinetto');

-- EF456GH: arrivato oggi
INSERT INTO ingresso (veicolo_id, stato, data_ingresso) VALUES
    (2, 'ARRIVATO', CURRENT_DATE + TIME '10:40');

-- IL789MN: pronto da ritirare
INSERT INTO ingresso (veicolo_id, stato, data_ingresso, data_inizio_lavorazione, data_fine_lavorazione, note) VALUES
    (3, 'PRONTO', CURRENT_DATE - 2 + TIME '14:00', CURRENT_DATE - 1 + TIME '08:00', CURRENT_DATE - 1 + TIME '16:30',
        'Sostituite pastiglie e dischi freno anteriori');
