# Smart School Management System - Database Schema Documentation

This document describes the design and relational model of the `school_db` database for the Smart School Management System.

## Tables and Description

| Table Name | Description | Key Foreign Keys |
|---|---|---|
| `users` | Contains all user login details, hashed passwords, and active status | None |
| `roles` | Predefined security roles (`ROLE_ADMIN`, `ROLE_TEACHER`, `ROLE_STUDENT`, `ROLE_PARENT`) | None |
| `user_roles` | Bridge table connecting users and roles (many-to-many relationship) | `user_id` -> `users.id`, `role_id` -> `roles.id` |
| `refresh_tokens` | Stores persistent JWT refresh tokens for secure session renewal and rotation | `user_id` -> `users.id` |
| `teachers` | Detail profiles for teachers, linked to user account | `user_id` -> `users.id` |
| `classes` | School classes (e.g. Class 10, Class 11) per academic year | `class_teacher_id` -> `teachers.id` |
| `sections` | Sections within a class (e.g. Section A, Section B) | `class_id` -> `classes.id`, `section_teacher_id` -> `teachers.id` |
| `subjects` | Master subject records (Mathematics, Science, English, etc.) | None |
| `class_subjects` | Subjects assigned to classes (many-to-many bridge) | `class_id` -> `classes.id`, `subject_id` -> `subjects.id` |
| `teacher_subjects` | Mapping of which teacher teaches which subject in a class/section combination | `teacher_id`, `subject_id`, `class_id`, `section_id` |
| `parents` | Profile info for student parents/guardians | `user_id` -> `users.id` |
| `students` | Detailed student info. Relates to parent, class, and section | `user_id` -> `users.id`, `parent_id` -> `parents.id`, `class_id` -> `classes.id`, `section_id` -> `sections.id` |
| `attendance` | Daily student attendance records | `student_id` -> `students.id`, `marked_by_id` -> `users.id` |
| `teacher_attendance` | Daily teacher attendance logs | `teacher_id` -> `teachers.id`, `marked_by_id` -> `users.id` |
| `exams` | High-level exam details (e.g. Weekly Test, Half-Yearly) | None |
| `exam_schedules` | Slot/Date details for specific subjects and classes inside an exam | `exam_id` -> `exams.id`, `class_id` -> `classes.id`, `subject_id` -> `subjects.id` |
| `marks` | Subject-wise obtained marks for students linked to an exam schedule | `student_id` -> `students.id`, `exam_schedule_id` -> `exam_schedules.id` |
| `report_cards` | Consolidated exam-wise report cards (final totals, percentages, grade) | `student_id` -> `students.id`, `exam_id` -> `exams.id` |
| `fee_structures` | Defined fee configurations (amounts, due dates) per class and academic year | `class_id` -> `classes.id` |
| `student_fees` | Specific student fee balances, discounts, late fee additions, and payment status | `student_id` -> `students.id`, `fee_structure_id` -> `fee_structures.id` |
| `payments` | Records of individual transactions against a student's outstanding fee invoice | `student_fee_id` -> `student_fees.id`, `created_by_id` -> `users.id` |
| `assignments` | Academic homework sheets posted by teachers with document file metadata | `class_id`, `section_id`, `subject_id`, `teacher_id` |
| `timetables` | Day-wise schedule for class periods and teachers to validate conflicts | `class_id`, `section_id`, `subject_id`, `teacher_id` |
| `notices` | Bulletin board announcements target-filtered by audience roles or classes | `class_id`, `created_by_id` |
| `notifications` | User-specific real-time alerts (attendance, result, due fee, notices) | `user_id` -> `users.id` |
| `audit_logs` | Security trail logging user auth actions and critical DB record changes | `user_id` -> `users.id` |

## Key Cascade Rules
- **User profiles** (`teachers`, `parents`, `students`): These utilize `ON DELETE RESTRICT` to prevent orphan user records and maintain system integrity.
- **Attendance, Marks, and Student Fees**: Set to `ON DELETE CASCADE` when the student is deleted.
- **Payment transactions**: Linked to `student_fees` with `ON DELETE CASCADE` to preserve accounting consistency on fee cancellations.
- **Timetables & Assignments**: Automatically removed if class or subject is deleted.

## Indexing Strategy
To ensure optimal performance, indexes are defined on:
1. `users(username)` (Unique index)
2. `students(admission_number)` (Unique index and search criteria)
3. `teachers(employee_id)` (Unique index)
4. `attendance(date)` (Frequent range filter checks)
5. `teacher_attendance(date)`
6. `refresh_tokens(token)`
