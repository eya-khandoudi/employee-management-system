# Architecture (SOLID)

This project follows **layered architecture** aligned with **SOLID** principles.

## Backend (Spring Boot)

```
com.eya.employeemanagement
├── EmployeeManagementApplication.java
│
├── domain/                          # Domain layer (entities & rules)
│   ├── entity/                      # JPA entities (Employee, Department, …)
│   └── enums/                       # Role, LeaveStatus
│
├── application/                     # Application layer (use cases)
│   ├── service/                     # Service interfaces (contracts)
│   ├── service/impl/                # Implementations (@Service)
│   └── port/out/                    # Outbound ports (e.g. FileStoragePort)
│
├── infrastructure/                  # Infrastructure (technical details)
│   ├── persistence/repository/      # Spring Data JPA
│   ├── security/                    # JWT, SecurityConfig, UserDetails
│   ├── storage/                     # LocalFileStorageService
│   └── config/                      # Dotenv, WebMvc, DataInitializer
│
└── presentation/                    # Presentation (HTTP API)
    ├── web/controller/              # REST controllers
    ├── dto/                         # Request / response DTOs
    ├── mapper/                      # Entity ↔ DTO mappers
    └── exception/                   # Global exception handler
```

### SOLID mapping

| Principle | How it is applied |
|-----------|-------------------|
| **S** – Single Responsibility | Controllers only handle HTTP; services hold business logic; repositories only persist data; mappers only convert types. |
| **O** – Open/Closed | New storage (S3, Azure) = new `FileStoragePort` implementation without changing services. |
| **L** – Liskov Substitution | Controllers depend on `EmployeeService` interface; Spring injects `EmployeeServiceImpl`. |
| **I** – Interface Segregation | Focused service interfaces (`AuthService`, `LeaveService`, …) instead of one large API. |
| **D** – Dependency Inversion | Application layer depends on `FileStoragePort`; infrastructure provides `LocalFileStorageService`. |

### Request flow

```
HTTP → presentation.web.controller → application.service → infrastructure.persistence.repository
                                                              → domain.entity
```

## Frontend (Angular)

```
frontend/src/app/
├── core/                 # Auth, guards, interceptors, shared Page model
├── features/             # One folder per business area
│   ├── auth/             # auth.models.ts + login/register components
│   ├── dashboard/        # dashboard.models.ts + component
│   ├── employees/        # employees.models.ts + component
│   ├── departments/      # departments.models.ts + component
│   ├── leaves/           # leaves.models.ts + admin/my-leaves components
│   └── profile/          # profile.models.ts + component
├── app.routes.ts
└── app.component.*
```

Each feature keeps **all its TypeScript interfaces** in a single `*.models.ts` file next to its components.

| Principle | How it is applied |
|-----------|-------------------|
| **S** | Each feature owns its components; `AuthService` only handles authentication. |
| **D** | Components use `AuthService` / `HttpClient` via injection, not hard-coded API calls in templates. |

## Dependency rules

- **domain** does not depend on Spring or web layers.
- **application** depends on **domain** and **port** interfaces, not on controllers.
- **infrastructure** and **presentation** depend inward on **application** and **domain**.
- **Controllers** never access repositories directly.
