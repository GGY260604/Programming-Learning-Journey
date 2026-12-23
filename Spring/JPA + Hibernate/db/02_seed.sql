-- =============================================================================
-- 02_seed.sql
-- Seeds sample students, slots (101-104), and bookings into notes_jpa_db.
-- Run db/01_schema.sql first, then run this script.
--
-- INSERT IGNORE makes this script safe to re-run without duplicate-key failures.
-- =============================================================================

USE notes_jpa_db;

-- -----------------------------------------------------------------------------
-- Sample students (explicit IDs 1-4; AUTO_INCREMENT advances past 4 automatically)
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO students (id, matric_no, full_name, email) VALUES
    (1, 'A2300101', 'Aina Rahman',   'aina.rahman@example.edu'),
    (2, 'A2300102', 'Daniel Tan',    'daniel.tan@example.edu'),
    (3, 'A2300103', 'Priya Nair',    'priya.nair@example.edu'),
    (4, 'A2300104', 'Haris Zulkifli','haris.zulkifli@example.edu');

-- -----------------------------------------------------------------------------
-- Sample slots (IDs 101-104)
-- Dates span past and future so Chapter 2 (@Transient status) and Chapter 4
-- (After / Before / Between / upcoming searches) return clear, contrasting rows.
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO slots (id, title, location, starts_at, capacity) VALUES
    (101, 'ORM & Schema Review',       'Room B-204',        '2026-03-10 09:30:00.000000', 4),
    (102, 'JPQL Query Workshop',       'Lab A-101',         '2027-01-15 14:00:00.000000', 3),
    (103, 'Entity Mapping Clinic',     'Room B-210',        '2027-01-22 10:00:00.000000', 2),
    (104, 'Transaction Rollback Lab',  'Seminar Room C-301','2027-02-05 15:30:00.000000', 3);

-- Ensure subsequent IDENTITY inserts from Hibernate start cleanly at 105.
ALTER TABLE slots AUTO_INCREMENT = 105;

-- -----------------------------------------------------------------------------
-- Sample bookings (mix of CONFIRMED and CANCELLED enum values stored as strings)
-- Slot 104 is intentionally left unbooked so Chapter 5's existsBySlot_IdAndStatus
-- demo clearly distinguishes booked vs unbooked slots.
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO bookings (id, student_id, slot_id, status, booked_at, notes) VALUES
    (1, 1, 101, 'CONFIRMED', '2026-03-01 08:15:00.000000', 'Completed past review session'),
    (2, 1, 102, 'CONFIRMED', '2026-12-20 11:00:00.000000', 'Preparing questions on @Param'),
    (3, 2, 102, 'CANCELLED', '2026-12-21 09:40:00.000000', 'Schedule conflict with lab'),
    (4, 3, 103, 'CONFIRMED', '2026-12-22 16:20:00.000000', 'Bringing draft ER diagram');

ALTER TABLE bookings AUTO_INCREMENT = 5;
