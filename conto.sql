CREATE TABLE IF NOT EXISTS clienti(
    id_cliente INTEGER PRIMARY KEY UNIQUE,
    nome VARCAHR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    cellulare VARCHAR(20) NOT NULL,
);

CREATE TABLE IF NOT EXISTS conti(
    id_conto INTEGER PRIMARY KEY NOT NULL,
    id_cliente INTEGER NOT NULL REFERENCES clienti(id_cliente) ON DELETE CASCADE,
    iban VARCHAR(34) NOT NULL UNIQUE,
    filiale VARCHAR(100) NOT NULL,
    saldo NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (saldo >=0),
    data_creazione TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transazioni(
    id_transazione INTEGER PRIMARY KEY NOT NULL,
    id_conto INTEGER NOT NULL REFERENCES conti(id_conto) ON DELETE RESTRICT,
    tipo VARCHAR(30) NOT NULL
                CHECK (tipo IN('bonifico','ricarica_prepagata','ricarica_telefonica')),
    data TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    importo NUMERIC(12,2) NOT NULL CHECK (importo > 0),
    nome_beneficiario VARCHAR(100),
    iban_dest VARCHAR(30),
    causale TEXT,
    id_carta INTEGER,
    numero_telefonico VARCHAR(30),
    operatore_telefonico VARCHAR(20)
);

CREATE INDEX IF NOT EXISTS index_transazioni_id_conto ON transazioni(id_conto);
CREATE INDEX IF NOT EXISTS index_conti_id_cliente ON conti(id_cliente);