-- Sample data for Smart School Management System
USE school_db;

-- 1. Roles
INSERT INTO roles (id, name) VALUES (1, 'ROLE_ADMIN');
INSERT INTO roles (id, name) VALUES (2, 'ROLE_TEACHER');
INSERT INTO roles (id, name) VALUES (3, 'ROLE_STUDENT');
INSERT INTO roles (id, name) VALUES (4, 'ROLE_PARENT');

-- 2. Users (Password is 'password' for all, BCrypt: $2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG)
INSERT INTO users (id, username, password, email, status) VALUES 
(1, 'admin', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'admin@school.com', 'ACTIVE'),
(2, 'teacher1', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'teacher1@school.com', 'ACTIVE'),
(3, 'teacher2', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'teacher2@school.com', 'ACTIVE'),
(4, 'parent1', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'parent1@school.com', 'ACTIVE'),
(5, 'parent2', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'parent2@school.com', 'ACTIVE'),
(6, 'student1', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'student1@school.com', 'ACTIVE'),
(7, 'student2', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'student2@school.com', 'ACTIVE'),
(8, 'student3', '$2a$10$RzUfQd1/dK/yQy8.38a74eXoE369.3F7iFpQ2F/89F9i2wD6P5pKG', 'student3@school.com', 'ACTIVE');

-- 3. User Roles mapping
INSERT INTO user_roles (user_id, role_id) VALUES 
(1, 1), -- Admin
(2, 2), -- Teacher 1
(3, 2), -- Teacher 2
(4, 4), -- Parent 1
(5, 4), -- Parent 2
(6, 3), -- Student 1
(7, 3), -- Student 2
(8, 3); -- Student 3

-- 4. Teachers
INSERT INTO teachers (id, user_id, employee_id, first_name, last_name, phone_number, gender, dob, joining_date, qualification, specialization, address, status) VALUES
(1, 2, 'EMP001', 'John', 'Doe', '9876543210', 'MALE', '1985-05-15', '2020-08-01', 'M.Sc. Mathematics', 'Mathematics', '123 Main St, Springfield', 'ACTIVE'),
(2, 3, 'EMP002', 'Sarah', 'Smith', '9876543211', 'FEMALE', '1988-11-23', '2021-06-15', 'Ph.D. Physics', 'Science', '456 Oak Rd, Springfield', 'ACTIVE');

-- 5. Classes
INSERT INTO classes (id, name, code, academic_year, class_teacher_id) VALUES
(1, 'Class 10', 'C10', '2026-2027', 1),
(2, 'Class 11', 'C11', '2026-2027', 2);

-- 6. Sections
INSERT INTO sections (id, name, code, class_id, section_teacher_id) VALUES
(1, 'Section A', 'A', 1, 1),
(2, 'Section B', 'B', 1, NULL),
(3, 'Section A', 'A', 2, 2);

-- 7. Subjects
INSERT INTO subjects (id, name, code, description) VALUES
(1, 'Mathematics', 'MATH101', 'Algebra, Geometry, Trigonometry'),
(2, 'Science', 'SCI101', 'Physics, Chemistry, Biology'),
(3, 'English', 'ENG101', 'Grammar and Literature');

-- 8. Class Subjects
INSERT INTO class_subjects (class_id, subject_id) VALUES
(1, 1),
(1, 2),
(1, 3),
(2, 1),
(2, 2),
(2, 3);

-- 9. Teacher Subjects Assignment
INSERT INTO teacher_subjects (id, teacher_id, subject_id, class_id, section_id) VALUES
(1, 1, 1, 1, 1), -- John Doe teaches Math in Class 10 Sec A
(2, 1, 1, 1, 2), -- John Doe teaches Math in Class 10 Sec B
(3, 2, 2, 1, 1), -- Sarah Smith teaches Science in Class 10 Sec A
(4, 2, 2, 2, 3); -- Sarah Smith teaches Science in Class 11 Sec A

-- 10. Parents
INSERT INTO parents (id, user_id, father_name, mother_name, guardian_name, email, mobile_number, address, occupation) VALUES
(1, 4, 'Robert Johnson', 'Mary Johnson', 'Robert Johnson', 'parent1@school.com', '9876543212', '789 Pine Ave, Springfield', 'Software Engineer'),
(2, 5, 'David Miller', 'Lisa Miller', 'David Miller', 'parent2@school.com', '9876543213', '101 Elm Dr, Springfield', 'Doctor');

-- 11. Students
INSERT INTO students (id, user_id, parent_id, class_id, section_id, admission_number, roll_number, first_name, last_name, dob, gender, email, mobile_number, address, admission_date, status) VALUES
(1, 6, 1, 1, 1, 'ADM001', '10', 'Alice', 'Johnson', '2011-04-12', 'FEMALE', 'student1@school.com', '9876543214', '789 Pine Ave, Springfield', '2024-04-05', 'ACTIVE'),
(2, 7, 1, 1, 1, 'ADM002', '11', 'Bob', 'Johnson', '2011-08-25', 'MALE', 'student2@school.com', '9876543215', '789 Pine Ave, Springfield', '2024-04-05', 'ACTIVE'),
(3, 8, 2, 2, 3, 'ADM003', '10', 'Charlie', 'Miller', '2010-01-30', 'MALE', 'student3@school.com', '9876543216', '101 Elm Dr, Springfield', '2023-04-05', 'ACTIVE');

-- 12. Student Attendance
INSERT INTO attendance (student_id, date, status, remarks, marked_by_id) VALUES
(1, '2026-07-07', 'PRESENT', 'On time', 2),
(2, '2026-07-07', 'PRESENT', 'On time', 2),
(3, '2026-07-07', 'ABSENT', 'Unwell', 3),
(1, '2026-07-08', 'PRESENT', 'On time', 2),
(2, '2026-07-08', 'LATE', 'Traffic delay', 2),
(3, '2026-07-08', 'PRESENT', 'On time', 3),
(1, '2026-07-09', 'PRESENT', 'On time', 2),
(2, '2026-07-09', 'PRESENT', 'On time', 2),
(3, '2026-07-09', 'PRESENT', 'On time', 3);

-- 13. Teacher Attendance
INSERT INTO teacher_attendance (teacher_id, date, status, remarks, marked_by_id) VALUES
(1, '2026-07-08', 'PRESENT', 'Regular', 1),
(2, '2026-07-08', 'PRESENT', 'Regular', 1),
(1, '2026-07-09', 'PRESENT', 'Regular', 1),
(2, '2026-07-09', 'PRESENT', 'Regular', 1);

-- 14. Exams
INSERT INTO exams (id, name, type, start_date, end_date, academic_year, status) VALUES
(1, 'First Term Examination', 'HALF_YEARLY', '2026-09-10', '2026-09-20', '2026-2027', 'SCHEDULED'),
(2, 'Weekly Evaluation Test 1', 'UNIT_TEST', '2026-07-15', '2026-07-17', '2026-2027', 'SCHEDULED');

-- 15. Exam Schedules
INSERT INTO exam_schedules (id, exam_id, class_id, subject_id, exam_date, start_time, end_time, max_marks, passing_marks, room_number) VALUES
(1, 2, 1, 1, '2026-07-15', '09:00:00', '10:30:00', 50, 20, 'Room 101'),
(2, 2, 1, 2, '2026-07-16', '09:00:00', '10:30:00', 50, 20, 'Room 101'),
(3, 2, 2, 1, '2026-07-15', '11:00:00', '12:30:00', 50, 20, 'Room 201');

-- 16. Marks (For testing previous exams, we can add a completed unit test)
INSERT INTO exams (id, name, type, start_date, end_date, academic_year, status) VALUES
(3, 'Pre-Midterm Exams', 'UNIT_TEST', '2026-06-10', '2026-06-12', '2026-2027', 'COMPLETED');

INSERT INTO exam_schedules (id, exam_id, class_id, subject_id, exam_date, start_time, end_time, max_marks, passing_marks, room_number) VALUES
(4, 3, 1, 1, '2026-06-10', '09:00:00', '10:00:00', 25, 10, 'Room 101'),
(5, 3, 1, 2, '2026-06-11', '09:00:00', '10:00:00', 25, 10, 'Room 101');

INSERT INTO marks (student_id, exam_schedule_id, obtained_marks, remarks, graded_by_id) VALUES
(1, 4, 22.50, 'Excellent progress', 2),
(2, 4, 18.00, 'Good job', 2),
(1, 5, 20.00, 'Good understanding', 2),
(2, 5, 15.50, 'Can improve', 2);

-- 17. Report Cards
INSERT INTO report_cards (student_id, exam_id, total_obtained_marks, total_max_marks, percentage, grade, status, principal_remarks, teacher_remarks) VALUES
(1, 3, 42.50, 50.00, 85.00, 'A', 'PASS', 'Keep it up!', 'Hardworking student'),
(2, 3, 33.50, 50.00, 67.00, 'B', 'PASS', 'Needs regular practice', 'Attentive but easily distracted');

-- 18. Fee Structures
INSERT INTO fee_structures (id, fee_name, fee_category, amount, due_date, class_id, academic_year) VALUES
(1, 'Term 1 Tuition Fee C10', 'TUITION_FEE', 15000.00, '2026-07-31', 1, '2026-2027'),
(2, 'Term 1 Tuition Fee C11', 'TUITION_FEE', 18000.00, '2026-07-31', 2, '2026-2027'),
(3, 'Registration Fee', 'ADMISSION_FEE', 5000.00, '2026-04-30', NULL, '2026-2027');

-- 19. Student Fees Assignment
INSERT INTO student_fees (id, student_id, fee_structure_id, total_amount, discount_amount, late_fee, paid_amount, pending_amount, status) VALUES
(1, 1, 1, 15000.00, 1000.00, 0.00, 14000.00, 0.00, 'PAID'), -- Alice paid, with 1000 discount
(2, 2, 1, 15000.00, 0.00, 0.00, 5000.00, 10000.00, 'PARTIALLY_PAID'), -- Bob paid 5000
(3, 3, 2, 18000.00, 0.00, 200.00, 0.00, 18200.00, 'OVERDUE'); -- Charlie is overdue, late fee 200

-- 20. Payments
INSERT INTO payments (id, student_fee_id, payment_date, amount, payment_mode, transaction_id, receipt_number, remarks, created_by_id) VALUES
(1, 1, '2026-07-05 10:30:00', 14000.00, 'BANK_TRANSFER', 'TXN748921', 'REC-2026-0001', 'Full Term Fee payment', 1),
(2, 2, '2026-07-06 14:15:00', 5000.00, 'UPI', 'TXN839201', 'REC-2026-0002', 'Partial Payment', 1);

-- 21. Assignments
INSERT INTO assignments (id, title, description, class_id, section_id, subject_id, teacher_id, assignment_date, submission_date, file_name, file_size) VALUES
(1, 'Calculus Basics Sheet', 'Solve all 15 questions from Section 1.3 of the textbook.', 1, 1, 1, 1, '2026-07-08', '2026-07-15', 'calculus_sheet.pdf', 1048576),
(2, 'Newtonian Physics Project', 'Submit a brief synopsis of the design for your working model.', 1, 1, 2, 2, '2026-07-09', '2026-07-20', 'physics_guideline.pdf', 2048576);

-- 22. Timetables
INSERT INTO timetables (class_id, section_id, subject_id, teacher_id, day_of_week, period_number, start_time, end_time) VALUES
(1, 1, 1, 1, 'MONDAY', 1, '08:30:00', '09:20:00'),
(1, 1, 2, 2, 'MONDAY', 2, '09:20:00', '10:10:00'),
(1, 1, 3, 2, 'MONDAY', 3, '10:30:00', '11:20:00'),
(1, 1, 1, 1, 'TUESDAY', 1, '08:30:00', '09:20:00'),
(1, 1, 2, 2, 'TUESDAY', 2, '09:20:00', '10:10:00');

-- 23. Notices
INSERT INTO notices (id, title, description, notice_date, expiry_date, priority, target_audience, class_id, created_by_id) VALUES
(1, 'Independence Day Celebration', 'School will celebrate Independence Day on August 15th. Dress code is traditional.', '2026-07-09', '2026-08-16', 'MEDIUM', 'ALL', NULL, 1),
(2, 'Term 1 Syllabus Release', 'Term 1 exams syllabus is posted on the portal.', '2026-07-08', '2026-08-30', 'LOW', 'STUDENTS', 1, 1);

-- 24. Notifications
INSERT INTO notifications (id, user_id, title, message, type, is_read) VALUES
(1, 6, 'Assignment Assigned', 'New Math assignment has been assigned.', 'ASSIGNMENT', FALSE),
(2, 4, 'Fee Due Reminder', 'Term 1 Tuition Fee is due for Bob Johnson.', 'FEE_DUE', FALSE),
(3, 7, 'Exam Schedule Posted', 'Newtonian Physics exam schedule has been updated.', 'EXAM', FALSE);
