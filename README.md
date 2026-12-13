
# 🎓 College ERP Management System

A full-stack College Enterprise Resource Planning (ERP) application designed to streamline academic and administrative operations through a secure, centralized platform.

Built using Java, Spring Boot, Spring Security, Spring Data JPA, Hibernate, PostgreSQL, and Vanilla JavaScript.

## 🛠️ Technology Stack

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-green)
![Spring Security](https://img.shields.io/badge/Spring%20Security-green)
![Hibernate](https://img.shields.io/badge/Hibernate-ORM-brown)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue)
![JWT](https://img.shields.io/badge/JWT-Authentication-black)
![Maven](https://img.shields.io/badge/Maven-Build-red)
![JavaScript](https://img.shields.io/badge/JavaScript-ES6-yellow)
![HTML](https://img.shields.io/badge/HTML-5-orange)
![CSS](https://img.shields.io/badge/CSS-3-blue)

## 📌 Project Overview

The College ERP Management System provides a centralized
platform for managing students, faculty, departments,
courses, enrollments, attendance, examination results,
and announcements.

The application implements role-based access control
with separate dashboards for administrators, faculty,
and students.

## ✨ Key Features

### Administrator

- Manage departments, students, and faculty.
- Create courses and assign faculty members.
- Manage student course enrollments.
- Create student and faculty user accounts.
- Manage attendance and examination records.
- Publish and manage announcements.
- View administrative dashboard statistics.

### Faculty

- Secure login and personalized dashboard.
- View assigned courses.
- View students enrolled in assigned courses.
- Record and update student attendance.
- Enter and update examination marks.
- View institutional announcements.
- Access only authorized academic resources.

### Student

- Secure login and personalized dashboard.
- View personal profile and enrolled courses.
- View enrollment history.
- Track attendance and attendance percentage.
- View examination marks, grades, and results.
- Read institutional announcements.

## 🏗️ System Architecture

The application follows a layered architecture to ensure
separation of concerns, maintainability, and scalability.

```mermaid
flowchart TD
    A[HTML CSS JavaScript] --> B[REST API Request]
    B --> C[Spring Security Filter Chain]
    C --> D[REST Controller]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[Hibernate / JPA]
    G --> H[(PostgreSQL Database)]
    H --> G
    G --> F
    F --> E
    E --> D
    D --> I[JSON Response]
    I --> A
```

### Architecture Layers

| Layer | Responsibility |
|---|---|
| Presentation | Responsive role-based user interface |
| Controller | Handles HTTP requests and responses |
| Service | Implements business logic and transactions |
| Repository | Provides database access using Spring Data JPA |
| Entity | Represents relational database tables |
| DTO | Transfers validated request and response data |
| Security | Handles authentication and authorization |
| Exception | Provides centralized exception handling |

## 🔐 Security Implementation

- Stateless JWT-based authentication.
- BCrypt password hashing.
- Spring Security filter chain configuration.
- Role-based access control (RBAC).
- Method-level authorization using `@PreAuthorize`.
- Resource-level ownership validation.
- JWT signature, expiration, issuer, and audience validation.
- Environment variables for sensitive credentials.
- Protected REST API endpoints.

### Authentication Flow

```mermaid
sequenceDiagram
    participant U as User
    participant F as Frontend
    participant A as Authentication API
    participant S as Spring Security
    participant D as PostgreSQL

    U->>F: Enter email and password
    F->>A: POST /api/auth/login
    A->>S: Authenticate credentials
    S->>D: Retrieve user account
    D-->>S: User details and password hash
    S->>S: Verify BCrypt password
    S-->>A: Authenticated user
    A-->>F: JWT access token
    F->>A: GET /api/auth/me with Bearer token
    A-->>F: User role and profile
    F-->>U: Role-based dashboard
```

## 🗄️ Database Design

The application uses PostgreSQL with relational
constraints to maintain data integrity.

```mermaid
erDiagram
    DEPARTMENTS ||--o{ STUDENTS : contains
    DEPARTMENTS ||--o{ FACULTY : contains
    DEPARTMENTS ||--o{ COURSES : offers
    FACULTY ||--o{ COURSES : teaches
    STUDENTS ||--o{ ENROLLMENTS : registers
    COURSES ||--o{ ENROLLMENTS : includes
    ENROLLMENTS ||--o{ ATTENDANCE : records
    ENROLLMENTS ||--o{ MARKS : receives
    STUDENTS o|--o| USERS : linked_account
    FACULTY o|--o| USERS : linked_account

    ANNOUNCEMENTS {
        bigint id PK
        string title
        string message
        timestamp created_at
    }
```

### Database Tables

| Table | Purpose |
|---|---|
| users | Authentication and role management |
| departments | Academic department information |
| students | Student profiles |
| faculty | Faculty profiles |
| courses | Course and faculty assignments |
| enrollments | Student-course relationships |
| attendance | Daily attendance records |
| marks | Examination marks and results |
| announcements | Institutional announcements |

## ⚙️ Business Rules

- Student and faculty records belong to a department.
- Course faculty must belong to the selected department.
- Students can enroll only in eligible courses.
- Duplicate course enrollments are prevented.
- Student academic year must match the course semester.
- Attendance is recorded against an active enrollment.
- Duplicate attendance for the same enrollment and date is prevented.
- Obtained marks cannot exceed maximum marks.
- Grades and examination results are calculated automatically.
- Faculty can manage academic records only for assigned courses.
- Students can access only their own academic information.

## 🌐 REST API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/auth/login | Authenticate and generate JWT |
| GET | /api/auth/me | Retrieve authenticated user |

### Administration

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/departments | List departments |
| POST | /api/departments | Create department |
| GET | /api/students | List students |
| POST | /api/students | Create student |
| GET | /api/faculty | List faculty |
| POST | /api/faculty | Create faculty |
| GET | /api/courses | List courses |
| POST | /api/courses | Create course |
| POST | /api/enrollments | Enroll student |
| PATCH | /api/enrollments/{id}/cancel | Cancel enrollment |
| PATCH | /api/enrollments/{id}/reactivate | Reactivate enrollment |
| POST | /api/users/student | Create student account |
| POST | /api/users/faculty | Create faculty account |

### Faculty Portal

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/faculty/me/profile | Faculty profile |
| GET | /api/faculty/me/courses | Assigned courses |
| GET | /api/faculty/me/courses/{id}/students | Enrolled students |
| POST | /api/attendance | Record attendance |
| PATCH | /api/attendance/{id} | Update attendance |
| POST | /api/marks | Record examination marks |
| PATCH | /api/marks/{id} | Update marks |

### Student Portal

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/student/me/profile | Student profile |
| GET | /api/student/me/dashboard | Dashboard statistics |
| GET | /api/student/me/courses | Active courses |
| GET | /api/student/me/enrollments | Enrollment history |
| GET | /api/attendance/me | Attendance records |
| GET | /api/attendance/me/summary/{courseId} | Attendance summary |
| GET | /api/marks/me | Examination results |
| GET | /api/announcements | Announcements |

## 💡 Technical Highlights

- Layered architecture and constructor-based dependency injection.
- RESTful API development with appropriate HTTP status codes.
- Request and response DTOs using Java Records.
- Jakarta Bean Validation.
- Centralized exception handling using `@RestControllerAdvice`.
- Custom business exceptions.
- Transaction management using `@Transactional`.
- Hibernate dirty checking for entity updates.
- JPA entity relationships and lazy loading.
- EntityGraph-based fetch optimization.
- Pagination, sorting, filtering, and search.
- Database-level unique constraints.
- Responsive frontend with Fetch API integration.
- Secure resource ownership validation.

## 📁 Project Structure

```text
college-erp/
├── src/
│   ├── main/
│   │   ├── java/com/college/erp/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── util/
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   ├── index.html
│   │       │   └── dashboard.html
│   │       └── application.properties
│   └── test/
├── docs/
├── screenshots/
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 🚀 Installation and Setup

### Prerequisites

- JDK 21 or a compatible newer JDK
- PostgreSQL
- Git
- IntelliJ IDEA or another Java IDE
- Maven or the included Maven Wrapper

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/college-erp-management-system.git
cd college-erp-management-system
```

### 2. Create the PostgreSQL database

```sql
CREATE DATABASE college_erp_db;
```

### 3. Configure environment variables

Set the following environment variables through your IDE
run configuration or operating system.

| Variable | Purpose |
|---|---|
| DB_PASSWORD | PostgreSQL password |
| ERP_ADMIN_EMAIL | Initial administrator email |
| ERP_ADMIN_PASSWORD | Initial administrator password |
| ERP_JWT_SECRET | Base64-encoded JWT signing secret |

Use a strong administrator password and a cryptographically
random JWT secret containing at least 32 decoded bytes.

Never commit actual credentials to GitHub.

### 4. Verify application configuration

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/college_erp_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

app.admin.email=${ERP_ADMIN_EMAIL:}
app.admin.password=${ERP_ADMIN_PASSWORD:}

app.jwt.secret=${ERP_JWT_SECRET}
app.jwt.issuer=http://localhost:8080
app.jwt.audience=college-erp-api
app.jwt.access-token-expiration=900
```

The administrator account is initialized on first startup
when an administrator does not already exist.

### 5. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
./mvnw spring-boot:run
```

### 6. Access the application

Open:

http://localhost:8080/

Health check:

http://localhost:8080/api/health

## 🔄 Application Workflow

1. Administrator logs in securely.
2. Administrator creates departments.
3. Student and faculty profiles are registered.
4. Courses are created and assigned to faculty.
5. Students are enrolled in eligible courses.
6. Student and faculty login accounts are created.
7. Faculty records attendance and examination marks.
8. Students access their academic records.
9. Administrator publishes institutional announcements.

## 🧪 API Testing

The application supports REST API testing using Postman.

Important test scenarios:

- Valid and invalid login credentials.
- Missing and expired JWT access tokens.
- Unauthorized role access.
- Duplicate student and faculty records.
- Invalid course enrollment.
- Duplicate attendance records.
- Invalid examination marks.
- Cross-user resource access restrictions.
- Request validation and exception responses.

## 📸 Application Screenshots

Screenshots of the login page and role-based dashboards
will be available in the screenshots directory.

## 📚 Project Documentation

Detailed technical documentation and a complete application
working-flow guide will be available in the docs directory.

## 🔮 Future Enhancements

- Refresh token implementation and token revocation.
- Academic year and semester lifecycle management.
- Automated unit and integration testing.
- Email notifications.
- Timetable and examination scheduling.
- PDF and Excel report generation.
- Database migrations using Flyway.
- Docker-based deployment.
- CI/CD pipeline integration.

## 👨‍💻 Developer

**DineshRam A**

Aspiring Java Backend Developer

Skills: Java | Spring Boot | Spring Security |
Spring Data JPA | Hibernate | REST APIs | PostgreSQL

- GitHub: https://github.com/DINESHRAM01
- LinkedIn: www.linkedin.com/in/dineshram2111

## 📌 Project Status

Core academic management and role-based application
workflows completed.

Developed as a practical full-stack project to demonstrate
Java backend development, secure REST API design,
relational database management, and frontend integration.
