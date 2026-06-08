# Employee Management System

A full-stack web application I built to manage employees, departments, and leave requests. Admins get a dashboard and CRUD tools; employees can update their profile and submit leave requests. Authentication uses JWT with role-based access (**ADMIN** / **EMPLOYEE**).

**Repository:** [github.com/eya-khandoudi/employee-management-system](https://github.com/eya-khandoudi/employee-management-system)

## What it does

- **Authentication** — login, register, JWT-secured API
- **Admin** — dashboard stats, manage employees & departments, approve or reject leave requests
- **Employee** — view/edit profile, upload a profile picture, request and track leaves
- **Backend** — Spring Boot REST API, JPA, PostgreSQL (cloud-hosted via Neon in my setup)
- **Frontend** — Angular standalone components, route guards for admin vs employee areas

## Tech stack

| Layer | Technologies |
|-------|----------------|
| Backend | Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA |
| Database | PostgreSQL |
| Frontend | Angular 19, TypeScript, SCSS |
| Tooling | Maven Wrapper, npm |

## Screenshots

### Sign in & register

| Login | Register |
|-------|----------|
| ![Login](docs/screenshots/login.png) | ![Register](docs/screenshots/register.png) |

### Admin

| Dashboard | Employees |
|-----------|-------------|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Employees](docs/screenshots/employees.png) |

| Departments | Leave approvals |
|-------------|-------------------|
| ![Departments](docs/screenshots/departments.png) | ![Admin leaves](docs/screenshots/admin-leaves.png) |

### Employee

| Profile | My leaves |
|---------|-----------|
| ![Profile](docs/screenshots/profile.png) | ![My leaves](docs/screenshots/my-leaves.png) |

## Getting started

### Prerequisites

- **JDK 17+**
- **Node.js** (LTS)
- A **PostgreSQL** database (I use [Neon](https://neon.tech); any host that gives you a JDBC URL works)

### 1. Database configuration

Copy the example env file and add your connection details:

```powershell
cd D:\employeemanager
copy .env.example .env
```

Edit `.env`:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://YOUR_HOST:5432/YOUR_DATABASE?sslmode=require
SPRING_DATASOURCE_USERNAME=your_user
SPRING_DATASOURCE_PASSWORD=your_password
```

The backend loads `.env` on startup. This file is **not** committed to Git.

On first run, Hibernate creates the schema (`ddl-auto=update`) and seeds an admin account:

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@admin.com` | `admin123` |

### 2. Run the backend

```powershell
cd D:\employeemanager
.\mvnw.cmd spring-boot:run
```

API: `http://localhost:8080`

### 3. Run the frontend

```powershell
cd D:\employeemanager\frontend
npm install
npm start
```

App: `http://localhost:4200` (API URL is set in `frontend/src/environments/environment.ts`).

## API overview

| Area | Endpoints |
|------|-----------|
| Auth | `POST /api/auth/login`, `POST /api/auth/register` |
| Employee (self) | `GET /api/me`, `GET\|PUT /api/me/profile`, `POST /api/me/profile-picture`, `GET\|POST /api/me/leaves` |
| Admin | `GET /api/admin/dashboard`, CRUD on `/api/admin/employees`, `/api/admin/departments`, leave review on `/api/admin/leaves` |

Profile images are stored under `uploads/` and served at `/uploads/**`.

## Project structure

See **[ARCHITECTURE.md](ARCHITECTURE.md)** for the full SOLID layout.

```
employeemanager/
├── src/main/java/.../
│   ├── domain/              # Entities & enums
│   ├── application/         # Service interfaces & use cases
│   ├── infrastructure/      # JPA, security, storage, config
│   └── presentation/        # REST controllers, DTOs, mappers
├── frontend/src/app/
│   ├── core/                # Auth, guards, interceptors
│   └── features/            # auth, dashboard, employees, …
├── scripts/
├── docs/screenshots/
└── .env.example
```

## Author

**Eya Khandoudi** — [GitHub @eya-khandoudi](https://github.com/eya-khandoudi)

To refresh screenshots after UI changes (with backend and frontend running):

```powershell
npx playwright install chromium
node scripts/capture-screenshots.mjs
```
