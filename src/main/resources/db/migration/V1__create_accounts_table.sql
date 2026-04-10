-- V1: Criação da tabela de contas (accounts)
-- Representa a entidade Account (Conta Corrente)

CREATE TABLE accounts (
    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    customer_id UUID            NOT NULL,
    balance     NUMERIC(19, 4)  NOT NULL DEFAULT 0.0000,
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_accounts PRIMARY KEY (id),
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0),
    CONSTRAINT chk_accounts_status CHECK (status IN ('ACTIVE', 'BLOCKED', 'CLOSED'))
);

CREATE INDEX idx_accounts_customer_id ON accounts (customer_id);
