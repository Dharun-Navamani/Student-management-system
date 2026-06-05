# Placement Management System

Java full stack placement portal built with Spring Boot 3, Spring Security, Spring Data JPA, MySQL, Maven, Bootstrap 5, JavaScript, and Chart.js.

## Features

- Student, company, and admin authentication with BCrypt password hashing and JWT role-based access control.
- Student dashboard with profile editing, PDF resume upload/download, job search, CGPA eligibility checks, job applications, and application tracking.
- Company dashboard with job create/edit/delete, applicant lists, and application status updates.
- Admin dashboard with statistics, Chart.js analytics, student/company/job management tables, and Excel/PDF report exports.
- MySQL schema for `placement_db` with users, students, companies, jobs, applications, resumes, and reports tables.
- Responsive Bootstrap UI with dashboard cards, data tables, pagination-ready APIs, sorting, filtering, and dark mode.

## Requirements

- Java 21
- Maven 3.9+
- MySQL 8+
- VS Code with Java extensions

## Setup

1. Create the database:

```sql
CREATE DATABASE placement_db;
```

2. Run `db.sql` in MySQL, or allow Hibernate to create/update tables with `spring.jpa.hibernate.ddl-auto=update`.

3. Configure credentials in `src/main/resources/application.properties`, or set environment variables:

```text
DATABASE_URL=jdbc:mysql://localhost:3306/placement_db
DB_USERNAME=root
DB_PASSWORD=your_password
UPLOAD_DIR=uploads
```

4. Build and run:

```bash
mvn clean package
java -jar target/placement-management-1.0.0.jar
```

If Maven is not on PATH in this workspace, use:

```powershell
C:\Users\ndhar\.maven\maven-3.9.15\bin\mvn.cmd clean package
```

5. Open:

```text
http://localhost:8080/
```

## Default Admin

```text
email: admin@placement.com
password: Admin@123
```

## Frontend Pages

- `/` - Login and registration
- `/student.html` - Student dashboard
- `/student-profile.html` - Student profile and resume upload
- `/company.html` - Company dashboard
- `/company-profile.html` - Company profile
- `/admin.html` - Admin dashboard

## API Highlights

- `POST /api/auth/register/student`
- `POST /api/auth/register/company`
- `POST /api/auth/login`
- `GET /api/jobs`
- `POST /api/applications/apply`
- `POST /api/student/me/resume`
- `GET /api/admin/report/excel`
- `GET /api/admin/report/pdf`
