-- ============================================================
-- Схема БД: Система доставки кофе по подписке
-- PostgreSQL 17
-- ============================================================

DROP TABLE IF EXISTS delivery CASCADE;
DROP TABLE IF EXISTS client CASCADE;
DROP TABLE IF EXISTS rate CASCADE;
DROP TABLE IF EXISTS coffee_type CASCADE;
DROP TABLE IF EXISTS plantation CASCADE;

-- ============================================================
-- 1. Плантация (источник кофе)
-- ============================================================
CREATE TABLE plantation (
    id      SERIAL       PRIMARY KEY,
    country VARCHAR(64)  NOT NULL
);

-- ============================================================
-- 2. Вид кофе (зерно с профилем обжарки)
-- ============================================================
CREATE TABLE coffee_type (
    id               SERIAL       PRIMARY KEY,
    id_plantation    INT          NOT NULL REFERENCES plantation(id) ON DELETE CASCADE,
    roast_profile    VARCHAR(64)  NOT NULL,
    taste_descriptor VARCHAR(128) NOT NULL
);

-- ============================================================
-- 3. Тариф подписки
-- ============================================================
CREATE TABLE rate (
    id                  SERIAL    PRIMARY KEY,
    sending_frequency   INT       NOT NULL CHECK (sending_frequency > 0),  -- дней между отправками
    volume_of_supplies  INT       NOT NULL CHECK (volume_of_supplies > 0)  -- грамм в посылке
);

-- ============================================================
-- 4. Клиент
-- ============================================================
CREATE TABLE client (
    id                 SERIAL        PRIMARY KEY,
    id_rate            INT           NOT NULL REFERENCES rate(id),
    taste_preferences  VARCHAR(256),
    order_history      TEXT
);

-- ============================================================
-- 5. Посылка (доставка)
-- ============================================================
CREATE TABLE delivery (
    id          SERIAL       PRIMARY KEY,
    id_client   INT          NOT NULL REFERENCES client(id),
    id_type     INT          NOT NULL REFERENCES coffee_type(id),
    date        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    review      TEXT
);

-- ============================================================
-- Индексы
-- ============================================================
CREATE INDEX idx_delivery_client ON delivery(id_client);
CREATE INDEX idx_delivery_type   ON delivery(id_type);
CREATE INDEX idx_delivery_date   ON delivery(date);
CREATE INDEX idx_coffee_plantation ON coffee_type(id_plantation);
