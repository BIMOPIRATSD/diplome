-- ============================================================
-- ЭкоЦентр: база данных PostgreSQL
-- ============================================================

-- Роли пользователей
CREATE TABLE IF NOT EXISTS roles (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(20)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Пользователи
CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    role_id       INTEGER      NOT NULL REFERENCES roles(id),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    eco_points    INTEGER      NOT NULL DEFAULT 0,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Виды вторсырья
CREATE TABLE IF NOT EXISTS materials (
    id           SERIAL PRIMARY KEY,
    name         VARCHAR(100)   NOT NULL UNIQUE,
    description  TEXT,
    category     VARCHAR(50),
    price_per_kg NUMERIC(10,2)  NOT NULL DEFAULT 0.00,
    is_active    BOOLEAN        NOT NULL DEFAULT TRUE
);

-- Пункты приёма
CREATE TABLE IF NOT EXISTS reception_points (
    id            SERIAL PRIMARY KEY,
    name          VARCHAR(200) NOT NULL,
    address       VARCHAR(500) NOT NULL,
    phone         VARCHAR(20),
    working_hours VARCHAR(100),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Заявки клиентов на вывоз
CREATE TABLE IF NOT EXISTS client_requests (
    id                 SERIAL PRIMARY KEY,
    client_id          INTEGER      NOT NULL REFERENCES users(id),
    reception_point_id INTEGER               REFERENCES reception_points(id),
    driver_id          INTEGER               REFERENCES users(id),
    status             VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    pickup_address     VARCHAR(500),
    scheduled_date     DATE,
    notes              TEXT,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Материалы в заявке
CREATE TABLE IF NOT EXISTS request_items (
    id               SERIAL PRIMARY KEY,
    request_id       INTEGER        NOT NULL REFERENCES client_requests(id) ON DELETE CASCADE,
    material_id      INTEGER        NOT NULL REFERENCES materials(id),
    estimated_weight NUMERIC(10,3),
    actual_weight    NUMERIC(10,3)
);

-- Акты приёма вторсырья
CREATE TABLE IF NOT EXISTS material_receipts (
    id                 SERIAL PRIMARY KEY,
    operator_id        INTEGER        NOT NULL REFERENCES users(id),
    client_id          INTEGER                 REFERENCES users(id),
    reception_point_id INTEGER        NOT NULL REFERENCES reception_points(id),
    request_id         INTEGER                 REFERENCES client_requests(id),
    receipt_date       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount       NUMERIC(10,2)  NOT NULL DEFAULT 0.00,
    notes              TEXT
);

-- Строки акта приёма
CREATE TABLE IF NOT EXISTS receipt_items (
    id           SERIAL PRIMARY KEY,
    receipt_id   INTEGER        NOT NULL REFERENCES material_receipts(id) ON DELETE CASCADE,
    material_id  INTEGER        NOT NULL REFERENCES materials(id),
    weight       NUMERIC(10,3)  NOT NULL,
    price_per_kg NUMERIC(10,2)  NOT NULL,
    amount       NUMERIC(10,2)  NOT NULL
);

-- Партии на переработку
CREATE TABLE IF NOT EXISTS recycling_batches (
    id                 SERIAL PRIMARY KEY,
    operator_id        INTEGER        NOT NULL REFERENCES users(id),
    material_id        INTEGER        NOT NULL REFERENCES materials(id),
    reception_point_id INTEGER        NOT NULL REFERENCES reception_points(id),
    total_weight       NUMERIC(10,3)  NOT NULL,
    recycler_name      VARCHAR(200),
    recycler_contract  VARCHAR(100),
    status             VARCHAR(20)    NOT NULL DEFAULT 'PREPARED',
    sent_date          DATE,
    notes              TEXT,
    created_at         TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Финансовые транзакции и эко-баллы
CREATE TABLE IF NOT EXISTS transactions (
    id          SERIAL PRIMARY KEY,
    user_id     INTEGER        NOT NULL REFERENCES users(id),
    receipt_id  INTEGER                 REFERENCES material_receipts(id),
    amount      NUMERIC(10,2)  NOT NULL DEFAULT 0.00,
    eco_points  INTEGER                 DEFAULT 0,
    type        VARCHAR(30)    NOT NULL,
    description TEXT,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- Индексы
-- ============================================================
CREATE INDEX IF NOT EXISTS idx_users_username  ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email     ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role      ON users(role_id);
CREATE INDEX IF NOT EXISTS idx_requests_client ON client_requests(client_id);
CREATE INDEX IF NOT EXISTS idx_requests_driver ON client_requests(driver_id);
CREATE INDEX IF NOT EXISTS idx_requests_status ON client_requests(status);
CREATE INDEX IF NOT EXISTS idx_receipts_client ON material_receipts(client_id);
CREATE INDEX IF NOT EXISTS idx_batches_mat     ON recycling_batches(material_id);
