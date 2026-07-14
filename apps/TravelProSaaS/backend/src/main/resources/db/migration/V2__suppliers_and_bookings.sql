-- Suppliers (vendors the agency buys from) and the unified bookings table.

CREATE TABLE supplier (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    tenant_id   BIGINT       NOT NULL,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255),
    phone       VARCHAR(255),
    type        VARCHAR(20)  NOT NULL DEFAULT 'OTHER',
    address     VARCHAR(255),
    notes       VARCHAR(1000),
    active      TINYINT      NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT fk_supplier_tenant FOREIGN KEY (tenant_id) REFERENCES tenant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_supplier_tenant ON supplier (tenant_id);

-- Single table for TICKET / VISA / HOTEL. service_type is the discriminator; each
-- subtype's own columns are nullable.
CREATE TABLE booking (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    created_at        DATETIME(6)    NOT NULL,
    updated_at        DATETIME(6)    NOT NULL,
    tenant_id         BIGINT         NOT NULL,
    service_type      VARCHAR(20)    NOT NULL,
    customer_id       BIGINT         NOT NULL,
    supplier_id       BIGINT,
    reference         VARCHAR(40)    NOT NULL,
    status            VARCHAR(20)    NOT NULL DEFAULT 'CONFIRMED',
    booking_date      DATE           NOT NULL,

    -- money
    currency          VARCHAR(3)     NOT NULL DEFAULT 'USD',
    exchange_rate     DECIMAL(18,6)  NOT NULL DEFAULT 1,
    cost_amount       DECIMAL(18,2)  NOT NULL DEFAULT 0,
    sale_amount       DECIMAL(18,2)  NOT NULL DEFAULT 0,
    cost_amount_base  DECIMAL(18,2)  NOT NULL DEFAULT 0,
    sale_amount_base  DECIMAL(18,2)  NOT NULL DEFAULT 0,
    notes             VARCHAR(1000),

    -- TICKET
    pnr               VARCHAR(255),
    airline           VARCHAR(255),
    ticket_number     VARCHAR(255),
    passenger_name    VARCHAR(255),
    origin            VARCHAR(255),
    destination       VARCHAR(255),
    travel_date       DATE,
    return_date       DATE,

    -- VISA
    applicant_name    VARCHAR(255),
    passport_number   VARCHAR(255),
    country           VARCHAR(255),
    visa_type         VARCHAR(255),
    application_status VARCHAR(255),
    application_date  DATE,
    expiry_date       DATE,

    -- HOTEL
    guest_name        VARCHAR(255),
    hotel_name        VARCHAR(255),
    city              VARCHAR(255),
    check_in_date     DATE,
    check_out_date    DATE,
    rooms             INT,
    nights            INT,
    room_type         VARCHAR(255),

    PRIMARY KEY (id),
    CONSTRAINT uk_booking_tenant_reference UNIQUE (tenant_id, reference),
    CONSTRAINT fk_booking_tenant   FOREIGN KEY (tenant_id)   REFERENCES tenant (id),
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT fk_booking_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_booking_tenant_type ON booking (tenant_id, service_type);
CREATE INDEX idx_booking_tenant_date ON booking (tenant_id, booking_date);
CREATE INDEX idx_booking_customer ON booking (customer_id);
