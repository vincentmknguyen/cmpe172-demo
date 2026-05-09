-- TutorSchedule schema. CREATE TABLE IF NOT EXISTS lets Spring Boot rerun
-- this on every startup without errors.

CREATE TABLE IF NOT EXISTS users (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL,
    email       TEXT    NOT NULL UNIQUE,
    role        TEXT    NOT NULL CHECK(role IN ('STUDENT', 'TUTOR', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS tutors (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id     INTEGER NOT NULL UNIQUE,
    subject     TEXT    NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS availability_slots (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    tutor_id        INTEGER NOT NULL,
    start_time      TEXT    NOT NULL,
    end_time        TEXT    NOT NULL,
    status          TEXT    NOT NULL DEFAULT 'AVAILABLE' CHECK(status IN ('AVAILABLE', 'BOOKED')),
    min_notice_hrs  INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (tutor_id) REFERENCES tutors(id)
);

-- UNIQUE(slot_id) on appointments is the database-level guard against
-- double-booking — even if the application logic fails, the DB enforces at
-- most one appointment per slot.
CREATE TABLE IF NOT EXISTS appointments (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    slot_id     INTEGER NOT NULL UNIQUE,
    student_id  INTEGER NOT NULL,
    tutor_id    INTEGER NOT NULL,
    notes       TEXT,
    status      TEXT    NOT NULL DEFAULT 'CONFIRMED' CHECK(status IN ('CONFIRMED', 'CANCELLED')),
    created_at  TEXT    NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (slot_id)    REFERENCES availability_slots(id),
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (tutor_id)   REFERENCES tutors(id)
);
