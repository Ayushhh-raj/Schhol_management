# SETUP & DEPLOYMENT GUIDE

This guide provides step-by-step instructions to configure, run, and deploy the Smart School Management System.

## Prerequisites
Before starting, ensure you have the following installed:
- Java JDK 21 (Eclipse Temurin or OpenJDK)
- Node.js (v18 or higher)
- Maven (v3.9 or higher)
- MySQL Server (v8.0 or higher)
- Docker & Docker Compose (Optional)

---

## 1. Database Setup
The database schema and sample data are located in the `/database` folder.

1. Connect to your local MySQL server:
   ```bash
   mysql -u root -p
   ```
2. Create the target database:
   ```sql
   CREATE DATABASE school_db;
   ```
3. Load the SQL schema definition:
   ```bash
   mysql -u root -p school_db < database/schema.sql
   ```
4. Load sample credentials, classes, and timetable slots:
   ```bash
   mysql -u root -p school_db < database/sample-data.sql
   ```

---

## 2. Spring Boot Backend Setup
The backend application source code is in `/backend`.

1. Navigate to `/backend`:
   ```bash
   cd backend
   ```
2. Open `src/main/resources/application.properties` and verify your MySQL and Mail configurations:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/school_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=root
   ```
3. Compile and launch:
   ```bash
   mvn spring-boot:run
   ```
   The backend API will start on port `8080` (e.g. `http://localhost:8080/api/v1`).

---

## 3. React Frontend Setup
The frontend React SPA is in `/frontend`.

1. Navigate to `/frontend`:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start local development server:
   ```bash
   npm run dev
   ```
   The app will run locally (typically `http://localhost:5173`).
4. To compile a optimized production bundle:
   ```bash
   npm run build
   ```
   The static outputs will be written to `/frontend/dist`.

---

## 4. Run via Docker Compose
To run database, API gateway, and UI client synchronously:
```bash
docker-compose up --build
```
- **MySQL Container**: mapped on host port `3306`
- **Backend API**: mapped on host port `8080`
- **Frontend SPA Client**: served via Nginx on host port `80` (access via `http://localhost/`)
