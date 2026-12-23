-- =============================================================================
-- Persistence & Database Integration
-- File: db/01_schema.sql
-- Purpose: Create the notes_db database and the slots table.
-- =============================================================================

-- UTF8MB4 supports the full Unicode character set safely.
CREATE DATABASE IF NOT EXISTS notes_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE notes_db;

-- Each row represents one scheduled clinic session / slot.
-- Column naming note:
--   SQL convention uses snake_case (starts_at).
--   Java convention uses camelCase (startsAt) in Slot.java.
--   Mapping between them explicitly is one of JDBC's everyday chores
--   (and a key motivation for ORM frameworks).
CREATE TABLE IF NOT EXISTS slots (
    id        BIGINT       AUTO_INCREMENT PRIMARY KEY,
    service   VARCHAR(100) NOT NULL,
    location  VARCHAR(100) NOT NULL,
    starts_at DATETIME     NOT NULL
);

-- Optional least-privilege user setup (run as a MySQL admin user once).
-- Replace <STRONG_PASSWORD> with your own secret, then export the exact same
-- value into the DB_PASSWORD environment variable before running the app.
-- NEVER commit real passwords to SQL scripts, Java files, or Git repositories.
--
-- CREATE USER IF NOT EXISTS 'db_user'@'localhost' IDENTIFIED BY '<STRONG_PASSWORD>';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON notes_db.* TO 'db_user'@'localhost';
-- FLUSH PRIVILEGES;
