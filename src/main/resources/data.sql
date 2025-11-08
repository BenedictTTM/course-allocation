-- Sample data for Student Course Allocation System
-- This data is loaded automatically on startup for development/testing
-- Insert Students
INSERT INTO students (
        id,
        student_number,
        first_name,
        last_name,
        email,
        max_credits
    )
VALUES (
        1,
        'STU001',
        'Alice',
        'Johnson',
        'alice.johnson@university.edu',
        18
    ),
    (
        2,
        'STU002',
        'Bob',
        'Smith',
        'bob.smith@university.edu',
        18
    ),
    (
        3,
        'STU003',
        'Charlie',
        'Brown',
        'charlie.brown@university.edu',
        15
    ),
    (
        4,
        'STU004',
        'Diana',
        'Prince',
        'diana.prince@university.edu',
        21
    ),
    (
        5,
        'STU005',
        'Eve',
        'Wilson',
        'eve.wilson@university.edu',
        18
    );
-- Insert Courses
INSERT INTO courses (
        id,
        code,
        title,
        description,
        credits,
        capacity,
        schedule
    )
VALUES (
        1,
        'CS101',
        'Introduction to Computer Science',
        'Fundamentals of programming and computer science',
        3,
        30,
        'Mon/Wed 9:00-10:30'
    ),
    (
        2,
        'CS102',
        'Data Structures and Algorithms',
        'Study of fundamental data structures and algorithms',
        4,
        25,
        'Tue/Thu 10:00-12:00'
    ),
    (
        3,
        'MATH101',
        'Calculus I',
        'Differential and integral calculus',
        4,
        40,
        'Mon/Wed/Fri 11:00-12:00'
    ),
    (
        4,
        'MATH102',
        'Calculus II',
        'Advanced calculus topics',
        4,
        35,
        'Tue/Thu 13:00-15:00'
    ),
    (
        5,
        'ENG101',
        'English Composition',
        'Academic writing and composition',
        3,
        20,
        'Mon/Wed 14:00-15:30'
    ),
    (
        6,
        'CS201',
        'Database Systems',
        'Design and implementation of database systems',
        3,
        15,
        'Wed/Fri 15:00-16:30'
    ),
    (
        7,
        'CS301',
        'Software Engineering',
        'Principles and practices of software engineering',
        4,
        20,
        'Tue/Thu 9:00-11:00'
    ),
    (
        8,
        'PHY101',
        'Physics I',
        'Mechanics and thermodynamics',
        4,
        30,
        'Mon/Wed/Fri 10:00-11:00'
    );
-- Set up Prerequisites
-- CS102 requires CS101
INSERT INTO course_prerequisites (course_id, prerequisite_id)
VALUES (2, 1);
-- CS201 requires CS102
INSERT INTO course_prerequisites (course_id, prerequisite_id)
VALUES (6, 2);
-- CS301 requires CS201
INSERT INTO course_prerequisites (course_id, prerequisite_id)
VALUES (7, 6);
-- MATH102 requires MATH101
INSERT INTO course_prerequisites (course_id, prerequisite_id)
VALUES (4, 3);
-- Insert Sample Enrollments
-- Alice is enrolled in CS101, MATH101, and ENG101 (10 credits)
INSERT INTO enrollments (id, student_id, course_id, status, created_at)
VALUES (1, 1, 1, 'ENROLLED', CURRENT_TIMESTAMP),
    (2, 1, 3, 'ENROLLED', CURRENT_TIMESTAMP),
    (3, 1, 5, 'ENROLLED', CURRENT_TIMESTAMP);
-- Bob is enrolled in CS101 and MATH101 (7 credits)
INSERT INTO enrollments (id, student_id, course_id, status, created_at)
VALUES (4, 2, 1, 'ENROLLED', CURRENT_TIMESTAMP),
    (5, 2, 3, 'ENROLLED', CURRENT_TIMESTAMP);
-- Charlie is enrolled in MATH101 and ENG101 (7 credits)
INSERT INTO enrollments (id, student_id, course_id, status, created_at)
VALUES (6, 3, 3, 'ENROLLED', CURRENT_TIMESTAMP),
    (7, 3, 5, 'ENROLLED', CURRENT_TIMESTAMP);
-- Diana is enrolled in CS101, MATH101, PHY101 (11 credits)
INSERT INTO enrollments (id, student_id, course_id, status, created_at)
VALUES (8, 4, 1, 'ENROLLED', CURRENT_TIMESTAMP),
    (9, 4, 3, 'ENROLLED', CURRENT_TIMESTAMP),
    (10, 4, 8, 'ENROLLED', CURRENT_TIMESTAMP);
-- Set the sequence for auto-increment (H2 specific)
ALTER TABLE students
ALTER COLUMN id RESTART WITH 6;
ALTER TABLE courses
ALTER COLUMN id RESTART WITH 9;
ALTER TABLE enrollments
ALTER COLUMN id RESTART WITH 11;