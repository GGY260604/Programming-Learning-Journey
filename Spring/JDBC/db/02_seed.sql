-- =============================================================================
-- Persistence & Database Integration
-- File: db/02_seed.sql
-- Purpose: Seed sample clinic slots with explicit IDs 101-103.
-- =============================================================================

USE notes_db;

-- Explicit IDs (101-103) make the Worked Examples predictable and easy to test
-- (for example, updating slot 101 with executeUpdate() or searching "Room B").
-- MySQL automatically advances AUTO_INCREMENT past the highest inserted ID,
-- so subsequent INSERTs without an explicit id will start at 104.
--
-- Using INSERT IGNORE makes this script safe to re-run without duplicate-key
-- errors if IDs 101-103 already exist. (In production migrations, prefer
-- versioned tools like Flyway or Liquibase rather than manual seed scripts.)
INSERT IGNORE INTO slots (id, service, location, starts_at) VALUES
    (101, 'Java Clinic',    'Lab A-201', '2026-10-12 09:00:00'),
    (102, 'Project Clinic', 'Lab B-104', '2026-10-12 11:00:00'),
    (103, 'Design Clinic',  'Studio C-3', '2026-10-13 14:30:00');

-- Quick sanity check after running the script:
SELECT id, service, location, starts_at
FROM slots
ORDER BY id;
