-- V2: Criação da tabela de transações (transactions)
-- Representa registros imutáveis (append-only) do extrato financeiro

CREATE TABLE transactions (
    id           UUID            NOT NULL DEFAULT gen_random_uuid(),
    account_id   UUID            NOT NULL,
    amount       NUMERIC(19, 4)  NOT NULL,
    type         VARCHAR(30)     NOT NULL,
    timestamp    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    reference_id VARCHAR(255),

    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id)
        REFERENCES accounts (id) ON DELETE RESTRICT,
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),
    CONSTRAINT chk_transactions_type CHECK (
        type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT', 'INVESTMENT_DEBIT')
    )
);

CREATE INDEX idx_transactions_account_id  ON transactions (account_id);
CREATE INDEX idx_transactions_timestamp   ON transactions (timestamp DESC);
CREATE INDEX idx_transactions_type        ON transactions (type);
