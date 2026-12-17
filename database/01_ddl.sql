-- =========================================
-- DDL - Sistema de Renta de Vehiculos
-- PostgreSQL 17
-- =========================================

DROP TABLE IF EXISTS rental;
DROP TABLE IF EXISTS vehicle;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS customer;
DROP TABLE IF EXISTS employee;

CREATE TABLE employee (
    id              BIGSERIAL PRIMARY KEY,
    employee_number VARCHAR(20)  NOT NULL UNIQUE,
    full_name       VARCHAR(150) NOT NULL,
    birth_date      DATE         NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    password        VARCHAR(100) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE',
    active          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE customer (
    id          BIGSERIAL PRIMARY KEY,
    full_name   VARCHAR(150) NOT NULL,
    address     VARCHAR(255) NOT NULL,
    birth_date  DATE         NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)   NOT NULL UNIQUE,
    description VARCHAR(255),
    daily_rate  NUMERIC(10,2) NOT NULL CHECK (daily_rate > 0)
);

-- status: DISPONIBLE, RENTADO, MANTENIMIENTO (falla mecanica)
CREATE TABLE vehicle (
    id              BIGSERIAL PRIMARY KEY,
    plate           VARCHAR(15)   NOT NULL UNIQUE,
    brand           VARCHAR(50)   NOT NULL,
    model           VARCHAR(50)   NOT NULL,
    vehicle_year    INTEGER       NOT NULL,
    color           VARCHAR(30),
    seats           INTEGER       NOT NULL DEFAULT 5,
    transmission    VARCHAR(20)   NOT NULL DEFAULT 'MANUAL',
    daily_rate      NUMERIC(10,2) NOT NULL CHECK (daily_rate > 0),
    status          VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE',
    condition_notes VARCHAR(255),
    category_id     BIGINT        NOT NULL REFERENCES category(id),
    CONSTRAINT chk_vehicle_status CHECK (status IN ('DISPONIBLE','RENTADO','MANTENIMIENTO'))
);

-- status: ACTIVA, FINALIZADA
CREATE TABLE rental (
    id                BIGSERIAL PRIMARY KEY,
    customer_id       BIGINT        NOT NULL REFERENCES customer(id),
    vehicle_id        BIGINT        NOT NULL REFERENCES vehicle(id),
    employee_id       BIGINT        NOT NULL REFERENCES employee(id),
    start_date        DATE          NOT NULL,
    end_date          DATE          NOT NULL,
    return_date       DATE,
    daily_rate        NUMERIC(10,2) NOT NULL,
    estimated_total   NUMERIC(10,2) NOT NULL,
    final_total       NUMERIC(10,2),
    status            VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA',
    start_notes       VARCHAR(255),
    return_notes      VARCHAR(255),
    created_at        TIMESTAMP     NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_rental_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_rental_status CHECK (status IN ('ACTIVA','FINALIZADA'))
);

CREATE INDEX idx_rental_status ON rental(status);
CREATE INDEX idx_vehicle_status ON vehicle(status);
