-- TravelPro initial schema
-- Every business table carries tenant_id to isolate agencies (shared-DB multi-tenancy).

CREATE TABLE tenant (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6)  NOT NULL,
    name           VARCHAR(255) NOT NULL,
    slug           VARCHAR(255) NOT NULL,
    contact_email  VARCHAR(255),
    contact_phone  VARCHAR(255),
    base_currency  VARCHAR(3)   NOT NULL DEFAULT 'USD',
    status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (id),
    CONSTRAINT uk_tenant_slug UNIQUE (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE app_user (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6)  NOT NULL,
    tenant_id      BIGINT       NOT NULL,
    full_name      VARCHAR(255) NOT NULL,
    email          VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'AGENT',
    enabled        TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_email UNIQUE (email),
    CONSTRAINT fk_user_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_user_tenant ON app_user (tenant_id);

CREATE TABLE customer (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    created_at       DATETIME(6)   NOT NULL,
    updated_at       DATETIME(6)   NOT NULL,
    tenant_id        BIGINT        NOT NULL,
    name             VARCHAR(255)  NOT NULL,
    email            VARCHAR(255),
    phone            VARCHAR(255),
    type             VARCHAR(20)   NOT NULL DEFAULT 'INDIVIDUAL',
    document_number  VARCHAR(255),
    address          VARCHAR(255),
    notes            VARCHAR(1000),
    active           TINYINT(1)    NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT fk_customer_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_customer_tenant ON customer (tenant_id);
CREATE INDEX idx_customer_tenant_name ON customer (tenant_id, name);
