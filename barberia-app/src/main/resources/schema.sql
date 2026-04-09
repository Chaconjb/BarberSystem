-- ============================================================
-- Esquema de Base de Datos - Sistema de Gestión para Barberías
-- Base de datos: H2 (compatible con MySQL syntax)
-- ============================================================

-- Tabla de Barberías (Multi-tenant root)
CREATE TABLE IF NOT EXISTS barbershops (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(255) NOT NULL,
    address         VARCHAR(500),
    phone           VARCHAR(20),
    email           VARCHAR(255) UNIQUE,
    logo            VARCHAR(500),
    timezone        VARCHAR(50)  DEFAULT 'America/Mexico_City',
    currency        VARCHAR(3)   DEFAULT 'MXN',
    is_active       BOOLEAN      DEFAULT TRUE,
    subscription_plan VARCHAR(50) DEFAULT 'TRIAL',
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Usuarios
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    barbershop_id   BIGINT       NOT NULL,
    username        VARCHAR(100) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL,
    role            VARCHAR(50)  NOT NULL,
    employee_id     BIGINT,
    is_active       BOOLEAN      DEFAULT TRUE,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    last_login      TIMESTAMP,
    CONSTRAINT fk_users_barbershop FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
    CONSTRAINT unique_username_per_shop UNIQUE (barbershop_id, username)
);

-- Índice para autenticación rápida
CREATE INDEX IF NOT EXISTS idx_users_username_shop ON users(username, barbershop_id);

-- Tabla de Empleados
CREATE TABLE IF NOT EXISTS employees (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    barbershop_id   BIGINT       NOT NULL,
    user_id         BIGINT,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    phone           VARCHAR(20),
    email           VARCHAR(255),
    role            VARCHAR(50)  NOT NULL,
    specialties     TEXT,
    hire_date       DATE         NOT NULL,
    schedule        TEXT,
    hourly_rate     DECIMAL(10,2),
    commission_rate DECIMAL(5,2),
    is_active       BOOLEAN      DEFAULT TRUE,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_employees_barbershop FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
    CONSTRAINT fk_employees_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Índice para listar empleados activos por barbería
CREATE INDEX IF NOT EXISTS idx_employees_shop_active ON employees(barbershop_id, is_active);

-- Tabla de Clientes
CREATE TABLE IF NOT EXISTS clients (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    barbershop_id   BIGINT       NOT NULL,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    email           VARCHAR(255),
    birth_date      DATE,
    gender          VARCHAR(20),
    notes           TEXT,
    preferences     TEXT,
    total_visits    INT          DEFAULT 0,
    total_spent     DECIMAL(10,2) DEFAULT 0.00,
    last_visit      TIMESTAMP,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_clients_barbershop FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
    CONSTRAINT unique_phone_per_shop UNIQUE (barbershop_id, phone)
);

-- Tabla de Servicios
CREATE TABLE IF NOT EXISTS services (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    barbershop_id   BIGINT       NOT NULL,
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    duration        INT          NOT NULL,
    price           DECIMAL(10,2) NOT NULL,
    category        VARCHAR(50),
    is_active       BOOLEAN      DEFAULT TRUE,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_services_barbershop FOREIGN KEY (barbershop_id) REFERENCES barbershops(id)
);

-- Tabla de Citas
CREATE TABLE IF NOT EXISTS appointments (
    id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
    barbershop_id       BIGINT       NOT NULL,
    client_id           BIGINT       NOT NULL,
    barber_id           BIGINT       NOT NULL,
    service_id          BIGINT       NOT NULL,
    date                DATE         NOT NULL,
    start_time          TIME         NOT NULL,
    end_time            TIME         NOT NULL,
    status              VARCHAR(50)  NOT NULL DEFAULT 'SCHEDULED',
    price               DECIMAL(10,2) NOT NULL,
    payment_status      VARCHAR(50)  DEFAULT 'PENDING',
    notes               TEXT,
    cancellation_reason TEXT,
    created_at          TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointments_barbershop FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
    CONSTRAINT fk_appointments_client     FOREIGN KEY (client_id)     REFERENCES clients(id),
    CONSTRAINT fk_appointments_barber     FOREIGN KEY (barber_id)     REFERENCES employees(id),
    CONSTRAINT fk_appointments_service    FOREIGN KEY (service_id)    REFERENCES services(id)
);

-- Índices para consultas de disponibilidad y reportes
CREATE INDEX IF NOT EXISTS idx_appointments_barber_date  ON appointments(barber_id, date, status);
CREATE INDEX IF NOT EXISTS idx_appointments_client       ON appointments(client_id, status);
CREATE INDEX IF NOT EXISTS idx_appointments_shop_date    ON appointments(barbershop_id, date);

-- Tabla de Logs de Auditoría
CREATE TABLE IF NOT EXISTS audit_logs (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    barbershop_id   BIGINT       NOT NULL,
    user_id         BIGINT,
    action          VARCHAR(100) NOT NULL,
    resource_type   VARCHAR(50),
    resource_id     BIGINT,
    ip_address      VARCHAR(45),
    user_agent      TEXT,
    success         BOOLEAN      DEFAULT TRUE,
    error_message   TEXT,
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_barbershop FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
    CONSTRAINT fk_audit_user       FOREIGN KEY (user_id)       REFERENCES users(id)
);

-- Índice para consultas de auditoría por barbería y fecha
CREATE INDEX IF NOT EXISTS idx_audit_shop_date ON audit_logs(barbershop_id, created_at);
