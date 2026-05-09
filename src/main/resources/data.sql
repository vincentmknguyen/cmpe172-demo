-- Seed data. INSERT OR IGNORE keeps reruns idempotent.

INSERT OR IGNORE INTO users (id, name, email, role) VALUES (1, 'Alice Johnson', 'alice@tutor.edu', 'TUTOR');
INSERT OR IGNORE INTO users (id, name, email, role) VALUES (2, 'Bob Smith', 'bob@tutor.edu', 'TUTOR');
INSERT OR IGNORE INTO users (id, name, email, role) VALUES (3, 'Demo Student', 'demo@student.edu', 'STUDENT');

INSERT OR IGNORE INTO tutors (id, user_id, subject) VALUES (1, 1, 'Mathematics');
INSERT OR IGNORE INTO tutors (id, user_id, subject) VALUES (2, 2, 'English');

INSERT OR IGNORE INTO availability_slots (id, tutor_id, start_time, end_time, status, min_notice_hrs)
VALUES (1, 1, '2026-05-10 09:00', '2026-05-10 10:00', 'AVAILABLE', 2);

INSERT OR IGNORE INTO availability_slots (id, tutor_id, start_time, end_time, status, min_notice_hrs)
VALUES (2, 1, '2026-05-10 10:00', '2026-05-10 11:00', 'AVAILABLE', 2);

INSERT OR IGNORE INTO availability_slots (id, tutor_id, start_time, end_time, status, min_notice_hrs)
VALUES (3, 1, '2026-05-10 13:00', '2026-05-10 14:00', 'AVAILABLE', 2);

INSERT OR IGNORE INTO availability_slots (id, tutor_id, start_time, end_time, status, min_notice_hrs)
VALUES (4, 2, '2026-05-10 09:00', '2026-05-10 10:00', 'AVAILABLE', 1);

INSERT OR IGNORE INTO availability_slots (id, tutor_id, start_time, end_time, status, min_notice_hrs)
VALUES (5, 2, '2026-05-10 11:00', '2026-05-10 12:00', 'AVAILABLE', 1);

INSERT OR IGNORE INTO availability_slots (id, tutor_id, start_time, end_time, status, min_notice_hrs)
VALUES (6, 2, '2026-05-10 14:00', '2026-05-10 15:00', 'AVAILABLE', 1);
