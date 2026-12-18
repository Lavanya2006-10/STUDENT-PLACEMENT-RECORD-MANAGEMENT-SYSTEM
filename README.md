# CampusPlace Pro — Student Placement Record Management System

A full-stack, role-based **Student Placement Record Management System** built for an engineering college using **React.js (Bootstrap 5, Chart.js, React Icons)**, **Java 21 + Spring Boot**, **Spring Security + JWT**, and **MySQL**.

---

## Key Features

### 1. Role-Based Access Control (3 Roles)
- **Admin**: Full access to dashboard analytics, department & staff user management, student records, company management, placement drives, applications, offer letters, reports, and system **Audit Logs**.
- **Placement Officer**: Manage students, companies, placement drives, student applications across all 7 recruitment stages, aptitude/technical/HR interview rounds, offer letters, and Excel/PDF exports.
- **Student**: Self-registration with duplicate register-number prevention, secure login, profile & multi-resume management, **Smart Eligibility Checker** (CGPA & backlog rules), drive applications, live 7-stage status tracker, interview schedule & scores, offer letter download & response, and notifications.

### 2. Core & Advanced Capabilities
- **11 Normalized MySQL Tables**: `departments`, `users`, `students`, `resumes`, `companies`, `placement_drives`, `applications`, `interview_rounds`, `placement_results`, `notifications`, `audit_logs`.
- **Smart Eligibility Engine**: Dynamically evaluates student CGPA, active backlogs, company status, and application deadline before displaying eligibility and enforcing it on drive applications.
- **7-Stage Application Pipeline**: `APPLIED` → `SHORTLISTED` → `APTITUDE_CLEARED` → `TECHNICAL_CLEARED` → `HR_CLEARED` → `SELECTED` / `REJECTED`.
- **Automated Offer Letters & Reports**:
  - Auto-generates downloadable PDF Offer Letters on `SELECTED` status (plus custom PDF upload support).
  - Exports filtered Student Records and Campus Placement Analytics to **Excel (`.xlsx`)** and **PDF (`.pdf`)**.
- **Security**: BCrypt password hashing, stateless JWT authentication, `@PreAuthorize` role enforcement, input validation, path-traversal-safe file storage, and admin audit logging.
- **Email & In-App Notifications**: In-app notification center with optional SMTP email delivery via `JavaMailSender`.

---

## Project Structure

```text
STUDENT-PLACEMENT-RECORD-MANAGEMENT-SYSTEM/
├── backend/                     # Java 21 + Spring Boot 3.5 REST API + JWT + JPA
│   ├── src/main/java/com/placement/
│   │   ├── config/              # DataInitializer (sample demo dataset)
│   │   ├── controller/          # REST Controllers
│   │   ├── dto/                 # Request/Response DTOs
│   │   ├── entity/              # JPA Entities & Enums (11 tables)
│   │   ├── exception/           # GlobalExceptionHandler & custom exceptions
│   │   ├── repository/          # Spring Data JPA Repositories
│   │   ├── security/            # JWT service, filter & Spring Security config
│   │   └── service/             # Business logic, eligibility, exports, email, audit
│   ├── src/main/resources/application.yml
│   ├── src/test/                # JUnit 5 + MockMvc integration tests
│   ├── pom.xml
│   └── mvnw / mvnw.cmd
├── frontend/                    # React 18 (JavaScript) + Bootstrap 5 + Chart.js
│   ├── src/
│   │   ├── components/          # AppLayout, ConfirmModal, PaginationBar, StatusBadge
│   │   ├── context/             # AuthContext
│   │   ├── pages/               # Dashboard, Students, Companies, Drives, Applications, Reports, Admin, Student Portal
│   │   ├── services/            # Axios client & authorized file download helper
│   │   └── styles/theme.css     # Blue, White & Purple college placement theme
│   ├── package.json
│   └── vite.config.js
├── database/
│   ├── schema.sql               # Normalized MySQL 8.0+ DDL (PK, FK, UK, Indexes)
│   └── seed_data.sql            # Department reference SQL script
├── legacy/
│   └── PlacementRecordSystem.java  # Initial Java AWT prototype
└── docker-compose.yml           # Local MySQL 8.4 container setup
```

---

## Prerequisites

- **Java JDK 21**
- **MySQL 8.0+** (or Docker Desktop to run `docker-compose.yml`)
- **Node.js 20+ & npm**

---

## Setup & Execution Instructions

### 1. Database Setup (MySQL)

**Option A — Using Docker Compose:**
```bash
docker compose up -d
```

**Option B — Local MySQL Server:**
Run the SQL script in MySQL Workbench or CLI:
```bash
mysql -u root -p < database/schema.sql
```
*(Spring Boot also auto-creates `placement_db` if `createDatabaseIfNotExist=true` and seeds realistic demo data on first startup via `DataInitializer`.)*

### 2. Run the Spring Boot Backend

Configure environment variables if your MySQL credentials differ from defaults (`root` / `rootpassword`):
```bash
cd backend
# Windows PowerShell:
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run

# macOS / Linux:
DB_USERNAME=root DB_PASSWORD=your_mysql_password ./mvnw spring-boot:run
```
Backend runs at: `http://localhost:8080`

**Run Backend Integration Tests:**
```bash
cd backend
.\mvnw.cmd test
```

### 3. Run the React Frontend

```bash
cd frontend
npm install
npm run dev
```
Frontend runs at: `http://localhost:5173` (proxying `/api` requests to `http://localhost:8080`).

**Production Build:**
```bash
cd frontend
npm run build
```

---

## Deploying to Vercel (Frontend) + Cloud Backend

> **Note:** Vercel hosts the **React Vite frontend** (`vercel.json` and `frontend/vercel.json` are pre-configured with SPA rewrites). Because the backend is **Java 21 + Spring Boot + MySQL**, deploy `backend/` separately using Docker (`backend/Dockerfile`) on a Java/Docker host such as Railway, Render, or Google Cloud Run, along with a managed MySQL 8.0+ database.

1. **Deploy Backend (`backend/Dockerfile`)**:
   - Set environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, and `CORS_ALLOWED_ORIGINS=https://your-app.vercel.app,https://*.vercel.app`.
2. **Deploy Frontend on Vercel**:
   - Import the GitHub repository in [Vercel](https://vercel.com/new) (root `vercel.json` automatically builds `frontend/` into `frontend/dist`).
   - Add environment variable: `VITE_API_BASE_URL=https://your-deployed-backend-url/api`.
   - Click **Deploy**.

---

## Demo Login Accounts

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@college.edu` | `Admin@123` |
| **Placement Officer** | `officer@college.edu` | `Officer@123` |
| **Student (Placed)** | `student2@college.edu` | `Student@123` |
| **Student (Unplaced)** | `student3@college.edu` | `Student@123` |

*(Or register a brand-new student account directly from `/register`!)*

---

## Optional Email Configuration

To enable real SMTP email notifications alongside in-app alerts, set:
```bash
MAIL_ENABLED=true
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password
```
