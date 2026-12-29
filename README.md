# SkylerTech School Management System (ERP)

### A Modern, Full-Stack School Management Platform
**Developed by Skyler Tech Info**

A centralized School ERP for managing academic operations, student and teacher records, attendance, fees, examinations, timetables, parent communication, and institutional reporting through role-based portals.

## Live Application

| Component | URL |
|---|---|
| Live Frontend | https://skylertech-school-frontend.onrender.com |
| Live Backend API | https://skylertech-school-backend.onrender.com |
| QA Tester Guide (Markdown) | [docs/TESTER_GUIDE.md](docs/TESTER_GUIDE.md) |
| QA Tester Guide (Printable PDF) | [docs/TESTER_GUIDE.pdf](docs/TESTER_GUIDE.pdf) |
| Source Repository | https://github.com/Ayushhh-raj/Schhol_management |

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Role-Based Portals](#role-based-portals)
- [New Features: Staff Attendance and Confidential Parent Complaints](#new-features-staff-attendance-and-confidential-parent-complaints)
- [Performance and Architecture](#performance-and-architecture)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation and Setup](#installation-and-setup)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Security and Privacy](#security-and-privacy)
- [Reporting and Analytics](#reporting-and-analytics)
- [QA and Testing](#qa-and-testing)
- [Future Enhancements](#future-enhancements)
- [Contributing](#contributing)
- [License](#license)
- [Author](#author)

---

## Overview

SkylerTech School Management System is designed to bring a school's day-to-day academic, administrative, financial, and communication workflows into one platform.

The system provides separate experiences for administrators, teachers, parents, and students. Access to information and operations is controlled by user roles, helping each type of user work with the information relevant to them.

### Core Objectives

- Centralize student, parent, teacher, class, and subject records.
- Simplify student and staff attendance management.
- Organize class schedules, teacher assignments, and examinations.
- Track fee invoices, payments, and outstanding balances.
- Enable parent-school communication with an administrator-mediated complaint process.
- Protect sensitive student and parent information through role-based visibility.
- Generate academic, attendance, and financial reports.

---

## Key Features

### 1. Authentication and Role-Based Access

- JWT-based authentication.
- Role-based access for Admin, Teacher, Parent, and Student portals.
- Protected application workflows and REST API endpoints.
- Stateless authentication architecture.
- Refresh-token rotation support, as configured in the application.

### 2. Student, Parent, and Teacher Records

- Create and manage student and teacher records.
- Parent-child account linking and unlinking.
- Student admission and roll-number handling.
- Profile photo uploads.
- Search, filtering, and pagination.
- Role-appropriate directory and profile visibility.

### 3. Classes, Sections, and Subjects

- Create and manage classes and sections.
- Organize subjects and map them to classes.
- Manage teacher-subject assignments.
- Safeguard dependent records during deletion.

### 4. Student Attendance

- Record and review student attendance.
- Attendance summaries and daily logs.
- Attendance visibility across the relevant role-based dashboards.

### 5. Teacher Attendance with Camera and GPS Verification

Teachers can mark their own attendance through the teacher-facing attendance workflow. The browser requests the required device permissions before attempting to capture attendance evidence:

- **Camera access:** Used for the camera-based attendance step.
- **Location access:** Used to obtain GPS coordinates for the attendance punch.
- **Timestamped record:** The attendance record is associated with its date and time.
- **Administrator visibility:** Submitted teacher attendance records are available to the administrator for review and attendance tracking.

The camera and location permissions depend on the device, browser, and deployment context. Users must grant the requested permissions for the corresponding capture steps to work. Location accuracy can vary with device settings and environmental conditions.

> This feature is intended to support attendance verification. Camera access and GPS data should be handled only for the stated attendance purpose and in accordance with the school's privacy policy.

### 6. Teacher Roster and Timetable

- Monday–Saturday teacher roster.
- Period-wise timetable grid.
- Bulk assignment across multiple days.
- Teacher-subject linking.
- Copy Monday assignments to other weekdays.
- Teacher schedule conflict detection.
- All-teacher availability matrix.
- Class timetable and configurable break/lunch row.
- Printable timetable views.

### 7. Fee and Billing Management

- Fee structure creation and class-wise assignment.
- Fee dues tracker with class, section, status, and search filters.
- Record full or partial payments.
- Allocate payments against outstanding invoices.
- Total-dues and single-invoice payment workflows.
- FIFO allocation where applicable.
- Generate downloadable PDF payment receipts.
- Fee reminder workflows for individual students, classes, sections, or the school.
- Review parent-submitted QR payment proofs.
- Approve or reject submitted payment proofs with remarks.
- Update fee records and send relevant notifications after approval.

### 8. Parent Portal and Fee Payments

- Dashboard with multi-child switching.
- Attendance statistics and attendance history.
- Homework, holidays, notices, and examination timetable.
- Report card and invoice access.
- School QR-based fee payment workflow.
- Full or custom partial payment amount.
- Remaining-balance and allocation preview.
- Payment screenshot submission and approval history.
- Health alerts with an acknowledgement workflow.

### 9. Confidential Parent Complaint Box

The Parent Portal includes a complaint facility for raising concerns about a teacher or a school-related matter.

The complaint workflow is intentionally administrator-mediated:

1. A parent submits a complaint through the Parent Portal.
2. The complaint is routed to the administrator for review.
3. The teacher does **not** receive a direct notification merely because a parent submitted a complaint.
4. The administrator reviews the complaint and decides whether it should be forwarded to the teacher.
5. When the administrator forwards it, the teacher receives the complaint information needed to respond, while the student's and parent's identifying details remain hidden from the teacher.

**Privacy objective:** This workflow is designed to reduce the risk of a student being singled out or targeted after a parent raises a concern. It gives the administrator control over escalation and limits the identifying information shown to the teacher.

The school should define an appropriate process for urgent safeguarding concerns, complaint review, follow-up, and record retention. Confidentiality should be enforced by the backend/API as well as the user interface; hiding fields only in the frontend is not sufficient.

### 10. Attendance, Medical Care, Holidays, and Homework

- Attendance management.
- Medical care information and alerts for authorized roles.
- Holiday and homework publishing.
- Health alert acknowledgement for parents.
- Student access restrictions for confidential medical-care information.

### 11. Examinations and Report Cards

- Examination and exam timetable management.
- Individual marks entry.
- Bulk marks entry through an Excel-style matrix.
- Configurable result and pass/fail evaluation.
- Report card generation and PDF downloads.

### 12. Notices and School Settings

- Bulletin board and school announcements.
- School name and tagline configuration.
- School logo and branding settings.
- UPI ID and payment QR configuration.
- Role-appropriate notice visibility.

### 13. Dashboards and Analytics

- Role-specific dashboard views.
- Student, teacher, and class summary metrics.
- Attendance percentage and trends.
- Fee collection and outstanding dues summaries.
- Financial trend visualizations.
- Active notices and operational indicators.

---

## Role-Based Portals

### Admin — `ROLE_ADMIN`

The administrator has access to school-wide operational and management features.

- Dashboard KPIs and financial/attendance summaries.
- Classes, sections, and subjects management.
- Teacher, student, and parent records.
- Parent-child linking and unlinking.
- Teacher attendance records, including timestamp and available camera/GPS attendance evidence.
- Teacher roster and timetable administration.
- Fee structures, dues, payment collection, reminders, and QR proof review.
- Attendance, medical care, holidays, homework, examinations, and marks.
- Report cards, notices, and school branding/settings.
- Parent complaint review and controlled forwarding to teachers.

### Teacher — `ROLE_TEACHER`

- Teacher dashboard and profile photo.
- Mark own attendance using the camera/GPS-enabled workflow.
- View assigned classes, subjects, and student roster.
- Student fee-clearance indicators where permitted.
- Attendance and academic operations.
- Medical care alerts for authorized teacher workflows.
- Holidays and homework.
- Teacher roster and timetable.
- Examinations and bulk marks entry.
- Report cards and student/parent directory with restricted financial information.
- Receive parent complaints only when they are forwarded by an administrator; student and parent identifying details are masked in the forwarded complaint view.

### Parent — `ROLE_PARENT`

- Parent dashboard and multi-child switcher.
- Attendance statistics and attendance history.
- Homework, holidays, notices, and examination timetable.
- Report card PDF downloads.
- Invoice and fee balance viewing.
- Full or partial fee payment through the school's QR workflow.
- Payment proof submission and approval history.
- Health alerts and acknowledgement.
- Submit confidential complaints through the Parent Portal; complaints are routed to the administrator rather than directly to the teacher.

### Student — `ROLE_STUDENT`

- Student dashboard and profile.
- Attendance percentage and permitted attendance information.
- Read-only fee information.
- Homework, holidays, and downloads.
- Examination timetable and report card PDFs.
- Notices and class routine.
- Medical Care / Health Alerts are restricted and hidden from the Student portal.

---

## Performance and Architecture

The application includes performance-oriented implementation choices described below. Exact behavior depends on the current backend and frontend configuration.

- **Parallel dashboard loading:** Uses `Promise.allSettled` for independent dashboard requests where implemented.
- **School settings cache:** In-memory caching with a 60-second TTL, localStorage persistence, and frontend cold-start retry behavior.
- **Authentication lookup cache:** A 30-second TTL cache in the custom user-details service.
- **JPA query optimization:** `@EntityGraph` usage for selected repository queries.
- **Hibernate batch fetching:** Reduces repeated database round trips for applicable relationships.
- **SQL aggregations:** Moves suitable summary calculations into database queries.
- **HTTP compression:** Gzip compression for supported responses.
- **Notification polling:** Notification drawer fetches on open; header badge polling is limited to visible tabs and a 60-second interval.

These optimizations are intended to reduce unnecessary network requests, database round trips, and dashboard loading overhead.

---

## Technology Stack

The project description identifies the following principal technologies. Confirm the current repository configuration and build files for exact versions and dependencies.

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.2 |
| Security | Spring Security, JWT |
| Frontend | React 19, Vite, JavaScript |
| Styling | Vanilla CSS |
| Icons | Lucide Icons |
| Database | PostgreSQL (Supabase) / MySQL, according to deployment configuration |
| API Communication | REST APIs |
| PDF Reports | OpenPDF |
| Excel Reports | Apache POI |
| Charts | Recharts |
| Backend Build | Maven |
| Frontend Build | npm |
| Version Control | Git, GitHub |
| Containerization | Docker, Docker Compose |
| Deployment | Render (frontend and backend) |

---

## System Architecture

The application follows a frontend/backend architecture.

```text
+-----------------------------------+
|          React Web Client         |
|           React + Vite            |
|                                   |
| Admin | Teacher | Parent | Student|
+----------------+------------------+
                 |
                 | HTTPS / REST API
                 | JWT Authorization
                 v
+-----------------------------------+
|          Spring Boot API          |
|                                   |
| Controllers                       |
| Services                          |
| Repositories                      |
| Security and Validation           |
| Attendance and Complaint Workflows|
| Reporting and Notifications       |
+----------------+------------------+
                 |
                 v
+-----------------------------------+
|             Database              |
| Student / Parent / Teacher Data   |
| Attendance / Timetable / Fees     |
| Examinations / Complaints         |
+-----------------------------------+

External device capabilities:
- Camera permission for teacher attendance capture
- GPS/location permission for teacher attendance punch
```

The frontend communicates with the backend through REST APIs. Protected operations use the application's authentication and authorization mechanisms. Camera and location capabilities are accessed by the teacher's browser/device when the relevant attendance workflow is used.

---

## Project Structure

The following is a high-level example. Refer to the repository for the exact current directory layout.

```text
Schhol_management/
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   └── vite.config.js
│
├── docs/
│   ├── TESTER_GUIDE.md
│   └── TESTER_GUIDE.pdf
│
├── docker-compose.yml
├── .gitignore
└── README.md
```

---

## Prerequisites

Install the software required by the project:

- Java JDK 21 (as identified by the project description).
- Maven.
- Node.js and npm.
- Access to the configured PostgreSQL/Supabase or MySQL database.
- Git.
- Docker Desktop (optional, for Docker-based workflows).

Verify the installations:

```bash
java -version
mvn -version
node --version
npm --version
git --version
docker --version
```

---

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/Ayushhh-raj/Schhol_management.git
cd Schhol_management
```

### 2. Configure and Run the Backend

Open a terminal at the project root:

```bash
cd backend
```

Configure the database connection and required environment variables using the property names expected by the backend configuration.

Run the backend with Maven:

```bash
mvn spring-boot:run
```

The backend port is determined by the application configuration.

### 3. Configure and Run the Frontend

Open a second terminal at the project root:

```bash
cd frontend
npm install
npm run dev
```

Open the local URL printed by Vite, commonly:

```text
http://localhost:5173
```

### 4. Run with Docker Compose

If the Compose configuration includes the services and environment variables required by your setup:

```bash
docker compose up --build
```

Stop the services:

```bash
docker compose down
```

Check the repository's Docker and environment configuration before running these commands in a production environment.

---

## Configuration

Keep secrets and environment-specific credentials outside source control.

Typical configuration values may include:

```properties
# Examples only — use the exact property names expected by the application.
server.port=${SERVER_PORT:8080}

spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}
```

Do not commit database passwords, JWT signing secrets, email credentials, API keys, or production environment files.

### Browser Permissions for Teacher Attendance

For the camera and GPS attendance workflow:

- Open the deployed frontend using HTTPS.
- Allow camera and location permissions when the browser prompts.
- Ensure device-level camera and location services are enabled.
- Check browser site permissions if a permission was previously blocked.
- GPS accuracy may vary depending on the device and environment.

Camera and geolocation access are controlled by the browser and operating system. The application cannot guarantee access when a user denies permission or the device does not provide the capability.

---

## API Documentation

The backend exposes REST APIs for application modules. Example module groupings may include:

| Module | Example Base Path |
|---|---|
| Authentication | `/api/auth` |
| Students | `/api/students` |
| Teachers | `/api/teachers` |
| Attendance | `/api/attendance` |
| Examinations | `/api/exams` |
| Fees | `/api/fees` |
| Timetable | `/api/timetable` |
| Dashboard | `/api/dashboard` |

These paths are illustrative, not a definitive endpoint inventory. Refer to the Spring Boot controllers for the actual routes, HTTP methods, request formats, and authorization rules.

API testing can be performed with Postman or another HTTP client.

---

## Security and Privacy

The application uses role-oriented access controls and protected workflows. Production deployments should verify the complete security behavior at both the frontend and backend layers.

Important security and privacy considerations include:

- Enforce authorization on the backend for every protected operation.
- Validate and sanitize user input server-side.
- Store passwords using an appropriate adaptive password hash.
- Protect JWT signing secrets and database credentials.
- Use HTTPS for all deployed application traffic.
- Apply restrictive CORS policies.
- Ensure sensitive student, parent, medical, and financial information is exposed only to authorized roles.
- Keep audit records for administrator actions and complaint forwarding where supported.
- Restrict access to camera/GPS attendance evidence to authorized school personnel.
- Define retention and deletion rules for attendance evidence and complaint records.

### Confidential Complaint Handling

A complaint should be visible to the parent who submitted it and to the authorized administrator(s) responsible for review. A teacher should receive a complaint only after an administrator forwards it. The forwarded teacher view should omit student and parent identifying details.

This privacy boundary must be implemented and tested on the backend/API response as well as in the UI. Avoid placing names, contact details, student IDs, or other identifying metadata in teacher-facing notifications, payloads, logs, or attachments unless the school's approved process explicitly requires it.

---

## Reporting and Analytics

The reporting capabilities include:

- Student and class rosters.
- Attendance summaries.
- Teacher attendance records.
- Examination and grade reports.
- Fee collection statements.
- Outstanding payment reports.
- PDF report cards and payment receipts.
- Excel-based marks workflows and exports where configured.

Apache POI is used for Excel-related functionality, while OpenPDF is used for PDF generation as described in the project overview.

---

## QA and Testing

A tester guide is available in the repository:

- [QA Tester Guide (Markdown)](docs/TESTER_GUIDE.md)
- [QA Tester Guide (Printable PDF)](docs/TESTER_GUIDE.pdf)

The following areas are especially important to test:

| Area | Suggested checks |
|---|---|
| Teacher attendance | Camera permission granted/denied, location permission granted/denied, timestamp saved, record visible to Admin |
| Location capture | GPS unavailable, low accuracy, permission revoked, repeat punch behavior |
| Parent complaints | Complaint reaches Admin, no direct teacher notification on submission |
| Complaint forwarding | Only Admin can forward; teacher sees complaint without parent/student identity |
| Role privacy | Student cannot access medical care; teacher cannot access restricted fee amounts or complaint identities |
| Fees | Full and partial payment, proof approval/rejection, balance updates, receipt generation |
| Timetable | Teacher/class conflicts and Monday–Saturday assignments |
| Reports | Report card and receipt PDF generation |
| Authentication | Valid/invalid credentials, expired tokens, role-based endpoint access |

Use test accounts and non-production data for QA. Do not use real student or parent personal information in screenshots, issue reports, or public test artifacts.

---

## Future Enhancements

Potential areas for future development include:

- Online payment gateway integration.
- SMS and messaging notifications.
- Enhanced audit dashboards and complaint lifecycle reporting.
- More advanced search, filtering, and pagination.
- Calendar synchronization.
- Mobile application enhancements.
- Automated database backups and retention policies.
- Broader automated integration and end-to-end testing.
- CI/CD deployment pipelines.

---

## Contributing

Contributions, bug reports, and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement and test your changes.
4. Commit with a descriptive message.
5. Open a pull request describing the changes.

Please avoid including real credentials, personal student information, or sensitive complaint details in commits and pull requests.

---

## License

No license has been specified yet. Until a license is added, the repository should not be assumed to grant permission for reuse, redistribution, or modification.

Add a suitable `LICENSE` file before accepting external contributions or distributing the project under explicit terms.

---

## Author

**Ayush Raj**  
Java Full Stack Developer  
**Skyler Tech Info**

- GitHub: [@Ayushhh-raj](https://github.com/Ayushhh-raj)
- Repository: [Schhol_management](https://github.com/Ayushhh-raj/Schhol_management)

<p align="center">
  Built to simplify school administration through technology — with a focus on accountability, usability, and student privacy.
</p>
