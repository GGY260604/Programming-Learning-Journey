-- =============================================================================
-- 01_schema.sql
-- Creates the notes_jpa_db database and tables matching our JPA @Entity classes.
--
-- Because application.properties uses:
--     spring.jpa.hibernate.ddl-auto=validate
-- Hibernate will compare every mapped column name, SQL type, and nullability
-- constraint against this schema when the application starts.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS notes_jpa_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE notes_jpa_db;

-- Drop child table before parent tables when resetting from scratch.
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS slots;
DROP TABLE IF EXISTS students;

-- -----------------------------------------------------------------------------
-- students -> mapped by com.example.jpanotes.c02_entity_mapping.F03_Student
-- -----------------------------------------------------------------------------
CREATE TABLE students (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    matric_no  VARCHAR(20)  NOT NULL,
    full_name  VARCHAR(120) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    CONSTRAINT pk_students PRIMARY KEY (id),
    CONSTRAINT uq_students_matric_no UNIQUE (matric_no),
    CONSTRAINT uq_students_email UNIQUE (email)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- slots -> mapped by com.example.jpanotes.c02_entity_mapping.F02_Slot
-- Notice there is NO 'status' column here because F02_Slot.status is marked
-- @Transient — it is computed in Java from starts_at, never persisted.
--
-- DATETIME(6) preserves microsecond precision and aligns cleanly with
-- Hibernate 6/7's LocalDateTime mapping under ddl-auto=validate.
-- -----------------------------------------------------------------------------
CREATE TABLE slots (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    title      VARCHAR(120) NOT NULL,
    location   VARCHAR(120) NOT NULL,
    starts_at  DATETIME(6)  NOT NULL,
    capacity   INT          NOT NULL,
    CONSTRAINT pk_slots PRIMARY KEY (id),
    CONSTRAINT chk_slots_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- bookings -> mapped by com.example.jpanotes.c05_entity_relationships.F02_Booking
--
-- Why VARCHAR(20) + CHECK instead of MySQL ENUM(...)?
--   With @Enumerated(EnumType.STRING), Hibernate 6/7 validates the column as
--   VARCHAR. Using MySQL ENUM(...) often causes ddl-auto=validate failures
--   (found [enum], expecting [varchar]). VARCHAR + CHECK gives strict DB-level
--   safety AND smooth Hibernate validation.
-- -----------------------------------------------------------------------------
CREATE TABLE bookings (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    student_id  BIGINT       NOT NULL,
    slot_id     BIGINT       NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    booked_at   DATETIME(6)  NOT NULL,
    notes       VARCHAR(255) NULL,
    CONSTRAINT pk_bookings PRIMARY KEY (id),
    CONSTRAINT fk_bookings_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_bookings_slot FOREIGN KEY (slot_id) REFERENCES slots (id),
    CONSTRAINT chk_bookings_status CHECK (status IN ('CONFIRMED', 'CANCELLED'))
) ENGINE=InnoDB;

-- Helpful secondary indexes for foreign keys and frequent WHERE/ORDER BY queries.
CREATE INDEX idx_slots_location ON slots (location);
CREATE INDEX idx_slots_starts_at ON slots (starts_at);
CREATE INDEX idx_bookings_student_id ON bookings (student_id);
CREATE INDEX idx_bookings_slot_status ON bookings (slot_id, status);

-- -----------------------------------------------------------------------------
-- Optional: Create the dedicated least-privilege MySQL user expected by
-- application.properties (replace <your-strong-password> with your own secret;
-- never commit real passwords to Git).
--
-- CREATE USER IF NOT EXISTS 'db_user'@'localhost' IDENTIFIED BY '<your-strong-password>';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON notes_jpa_db.* TO 'db_user'@'localhost';
-- FLUSH PRIVILEGES;
-- -----------------------------------------------------------------------------
