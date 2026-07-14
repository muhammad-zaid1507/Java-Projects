-- Ledger entries (double-column debit/credit, base currency) and payments.

CREATE TABLE ledger_entry (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    created_at    DATETIME(6)   NOT NULL,
    updated_at    DATETIME(6)   NOT NULL,
    tenant_id     BIGINT        NOT NULL,
    account_type  VARCHAR(20)   NOT NULL,
    account_id    BIGINT        NOT NULL,
    entry_date    DATE          NOT NULL,
    description   VARCHAR(255)  NOT NULL,
    debit         DECIMAL(18,2) NOT NULL DEFAULT 0,
    credit        DECIMAL(18,2) NOT NULL DEFAULT 0,
    source_type   VARCHAR(20)   NOT NULL,
    source_id     BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_ledger_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_ledger_account ON ledger_entry (tenant_id, account_type, account_id);
CREATE INDEX idx_ledger_source  ON ledger_entry (tenant_id, source_type, source_id);

CREATE TABLE payment (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    created_at    DATETIME(6)   NOT NULL,
    updated_at    DATETIME(6)   NOT NULL,
    tenant_id     BIGINT        NOT NULL,
    direction     VARCHAR(20)   NOT NULL,
    account_type  VARCHAR(20)   NOT NULL,
    account_id    BIGINT        NOT NULL,
    payment_date  DATE          NOT NULL,
    method        VARCHAR(20)   NOT NULL DEFAULT 'CASH',
    currency      VARCHAR(3)    NOT NULL DEFAULT 'USD',
    exchange_rate DECIMAL(18,6) NOT NULL DEFAULT 1,
    amount        DECIMAL(18,2) NOT NULL DEFAULT 0,
    amount_base   DECIMAL(18,2) NOT NULL DEFAULT 0,
    reference     VARCHAR(255),
    notes         VARCHAR(1000),
    PRIMARY KEY (id),
    CONSTRAINT fk_payment_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_payment_account   ON payment (tenant_id, account_type, account_id);
CREATE INDEX idx_payment_direction ON payment (tenant_id, direction);
CREATE INDEX idx_payment_date      ON payment (tenant_id, payment_date);
