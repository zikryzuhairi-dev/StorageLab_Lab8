CREATE TABLE IF NOT EXISTS lecturers (
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS campus_courses (
    code TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    credit INTEGER,
    lecturer_id INTEGER
);

INSERT OR REPLACE INTO lecturers (id, name) VALUES (1, 'Dr. Amir');
INSERT OR REPLACE INTO lecturers (id, name) VALUES (2, 'Dr. Nadia');

INSERT OR REPLACE INTO campus_courses (code, title, credit, lecturer_id) VALUES ('CSM3123', 'Mobile App Dev', 3, 1);
INSERT OR REPLACE INTO campus_courses (code, title, credit, lecturer_id) VALUES ('CSF3101', 'Database Systems', 3, 1);
INSERT OR REPLACE INTO campus_courses (code, title, credit, lecturer_id) VALUES ('CSP3201', 'Capstone Project', 4, 2);