-- Schema del database dell'officina
-- Da eseguire in DataGrip collegati con l'utente officina_app sul database officina.

DROP TABLE IF EXISTS ingresso;
DROP TABLE IF EXISTS veicolo;
DROP TABLE IF EXISTS proprietario;

CREATE TABLE proprietario (
    id        BIGSERIAL    PRIMARY KEY,
    nome      VARCHAR(100) NOT NULL,
    cognome   VARCHAR(100) NOT NULL,
    telefono  VARCHAR(20)  NOT NULL,
    email     VARCHAR(255)
);

CREATE TABLE veicolo (
    id               BIGSERIAL   PRIMARY KEY,
    targa            VARCHAR(7)  NOT NULL UNIQUE,
    proprietario_id  BIGINT      NOT NULL REFERENCES proprietario (id)
);

-- ogni riga e' una volta che il veicolo e' entrato in officina
CREATE TABLE ingresso (
    id                       BIGSERIAL   PRIMARY KEY,
    veicolo_id               BIGINT      NOT NULL REFERENCES veicolo (id),
    stato                    VARCHAR(20) NOT NULL DEFAULT 'ARRIVATO',
    data_ingresso            TIMESTAMP   NOT NULL,
    data_inizio_lavorazione  TIMESTAMP,
    data_fine_lavorazione    TIMESTAMP,
    data_ritiro              TIMESTAMP,
    -- lavori eseguiti sul veicolo durante questo ingresso
    note                     VARCHAR(1000),

    -- solo gli stati previsti
    CONSTRAINT ck_ingresso_stato CHECK (
        stato IN ('ARRIVATO', 'ACCETTATO', 'IN_LAVORAZIONE', 'PRONTO', 'RITIRATO')
    ),

    -- una data c'e' solo se lo stato l'ha gia' raggiunta
    CONSTRAINT ck_ingresso_date_coerenti_con_stato CHECK (
        (data_inizio_lavorazione IS NOT NULL) = (stato IN ('IN_LAVORAZIONE', 'PRONTO', 'RITIRATO'))
        AND (data_fine_lavorazione IS NOT NULL) = (stato IN ('PRONTO', 'RITIRATO'))
        AND (data_ritiro IS NOT NULL) = (stato = 'RITIRATO')
    ),

    -- le date devono essere in ordine
    CONSTRAINT ck_ingresso_ordine_date CHECK (
        (data_inizio_lavorazione IS NULL OR data_inizio_lavorazione >= data_ingresso)
        AND (data_fine_lavorazione IS NULL OR data_fine_lavorazione >= data_inizio_lavorazione)
        AND (data_ritiro IS NULL OR data_ritiro >= data_fine_lavorazione)
    )
);

-- un veicolo puo' avere un solo ingresso non ancora ritirato
CREATE UNIQUE INDEX ux_ingresso_aperto_per_veicolo
    ON ingresso (veicolo_id) WHERE stato <> 'RITIRATO';

-- per cercare velocemente lo storico di un veicolo
CREATE INDEX ix_ingresso_veicolo ON ingresso (veicolo_id);
