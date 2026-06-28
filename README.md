# MCMS - Mortgage & Contract Management System

A Spring Boot REST API backend for managing the full lifecycle of mortgage loans, contracts, payments, and compliance.

---

## Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA / Hibernate
- **Security**: BCrypt password hashing (JWT-ready)
- **Migrations**: Flyway
- **Build Tool**: Maven
- **Extras**: Lombok, SLF4J + Logback

---

## Prerequisites

- Java 17+
- PostgreSQL 12+
- Maven 3.8+

---

## Getting Started

```bash
# 1. Create PostgreSQL database
createdb contract_ai

# 2. Navigate to project
cd contract-ai-platform

# 3. Build project
./mvnw clean install

# 4. Run application
./mvnw spring-boot:run
```

API Base URL: `http://localhost:8080/api/v1`
Swagger UI: `http://localhost:8080/swagger-ui.html`

> Set environment variables before running:
> ```
> DB_PASSWORD=your_db_password
> JWT_SECRET=your_256bit_hex_secret
> ```

---

## Project Structure

```
src/main/java/com/ruzekiel/contract_ai_platform/
├── entity/           # 10 JPA entities
├── repository/       # 10 Spring Data repositories
├── service/          # 9 service interfaces
├── service/impl/     # 10 service implementations
├── controller/       # 7 REST controllers
├── dto/              # 13 DTOs
├── mapper/           # 5 entity-to-DTO mappers
├── exception/        # Custom exceptions + global handler
├── config/           # Spring MVC / CORS configuration
├── util/             # Utility & constants classes
└── ContractAiPlatformApplication.java
```

---

## Architecture

```
HTTP Request
    ↓
Controller   →  validates and receives HTTP input (DTOs)
    ↓
Service      →  business logic
    ↓
Repository   →  database access (Spring Data JPA)
    ↓
Entity       →  JPA-mapped DB tables
    ↑
Mapper       →  Entity ↔ DTO conversion
```

---

## End-to-End Workflow

```
1. Borrower registers           POST /api/v1/borrowers/register
2. Mortgage application         POST /api/v1/mortgages/apply
3. Documents uploaded           POST /api/v1/documents/upload
4. Risk analysis performed      POST /api/v1/risk-analysis/analyze
5. Mortgage approved/rejected   PUT  /api/v1/mortgages/{id}/approve | /reject
6. Contract generated           POST /api/v1/contracts/generate
7. Contract signed digitally    PUT  /api/v1/contracts/sign
8. Payment schedule created     GET  /api/v1/payments/mortgage/{id}/schedule
9. Payments tracked             PUT  /api/v1/payments/{id}/record
10. All actions audit logged    GET  /api/v1/audit-logs
```

---

## API Endpoints

### Auth `/api/v1/auth`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Register a new system user |
| POST | `/login` | Login and receive JWT token |

### Borrowers `/api/v1/borrowers`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/register` | Register new borrower |
| GET | `/{id}` | Get borrower by ID |
| GET | `/email/{email}` | Get borrower by email |
| GET | `/` | Get all borrowers |
| PUT | `/{id}` | Update borrower |
| DELETE | `/{id}` | Delete borrower |

### Mortgages `/api/v1/mortgages`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/apply` | Submit mortgage application |
| GET | `/{id}` | Get mortgage by ID |
| GET | `/borrower/{borrowerId}` | Get mortgages by borrower |
| GET | `/` | Get all mortgages |
| PUT | `/{id}/approve` | Approve mortgage |
| PUT | `/{id}/reject` | Reject mortgage |
| DELETE | `/{id}` | Delete mortgage |

### Contracts `/api/v1/contracts`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/generate` | Generate contract |
| GET | `/{id}` | Get contract by ID |
| GET | `/mortgage/{mortgageId}` | Get contracts by mortgage |
| GET | `/` | Get all contracts |
| PUT | `/sign` | Sign contract digitally |
| DELETE | `/{id}` | Delete contract |

### Documents `/api/v1/documents`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/upload` | Upload document |
| GET | `/{id}` | Get document by ID |
| GET | `/mortgage/{mortgageId}` | Get documents by mortgage |
| GET | `/borrower/{borrowerId}` | Get documents by borrower |
| GET | `/` | Get all documents |
| PUT | `/{id}/verify` | Verify document |
| DELETE | `/{id}` | Delete document |

### Risk Analysis `/api/v1/risk-analysis`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/analyze` | Perform risk analysis |
| GET | `/mortgage/{mortgageId}` | Get analysis by mortgage |
| GET | `/level/{level}` | Get analyses by risk level |
| GET | `/` | Get all analyses |
| DELETE | `/{id}` | Delete analysis |

### Payments `/api/v1/payments`
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/` | Create payment |
| GET | `/{id}` | Get payment by ID |
| GET | `/mortgage/{mortgageId}` | Get payments by mortgage |
| GET | `/mortgage/{id}/schedule` | Get payment schedule |
| GET | `/overdue` | Get overdue payments |
| PUT | `/{id}/record` | Record payment |
| DELETE | `/{id}` | Delete payment |

### Audit Logs `/api/v1/audit-logs`
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/{id}` | Get audit log by ID |
| GET | `/user/{userId}` | Get logs by user |
| GET | `/action/{action}` | Get logs by action |
| GET | `/entity` | Get logs by entity |
| GET | `/range` | Get logs by date range |
| GET | `/` | Get all logs |

---

## Business Rules & Validation

- Loan-to-value (LTV) ratio checks
- Credit score thresholds for mortgage eligibility
- Interest rate range: 0% – 15%
- Loan term range: 5 – 30 years (60 – 360 months)
- Document file size and type validation
- Payment amount tolerance checks
- Mortgage status lifecycle: `PENDING → APPROVED/REJECTED → CLOSED`
- Contract status workflow with version control
- Notification statuses: `PENDING → SENT/FAILED → READ`

---

## Risk Analysis

Evaluates the following factors automatically:
- Credit score
- Debt-to-income (DTI) ratio
- Employment stability
- Assigns a risk level: `LOW`, `MEDIUM`, or `HIGH`

---

## Security

- Password hashing with BCrypt
- JWT authentication (via `Authorization: Bearer <token>` header)
- Role-based access control (RBAC) — roles: `ADMIN`, `LOAN_OFFICER`, `BORROWER`, `AUDITOR`
- `DELETE` endpoints restricted to `ADMIN` only
- Audit logs restricted to `ADMIN` and `AUDITOR`
- CORS configured via `WebMvcConfig`
- Full audit trail for compliance
- Passwords and secrets loaded from environment variables

---

## Domain Entities

| Entity | Description |
|--------|-------------|
| `User` | System users with roles |
| `Role` | User roles (e.g. ADMIN, OFFICER) |
| `Borrower` | Loan applicant details |
| `Mortgage` | Loan application and status |
| `Document` | Uploaded supporting documents |
| `RiskAnalysis` | Risk evaluation per mortgage |
| `Contract` | Generated mortgage contract |
| `Payment` | Payment schedule and records |
| `Notification` | Email/SMS notifications |
| `AuditLog` | Full compliance audit trail |

---

## Future Enhancements

- [ ] Unit tests (JUnit 5 + Mockito)
- [ ] Integration tests (TestContainers)
- [ ] Docker + docker-compose
- [x] AWS S3 for document storage
- [ ] AWS SES for email notifications
- [ ] Redis caching
- [ ] WebSocket real-time notifications
- [ ] Elasticsearch for audit log analytics
- [ ] Microservices architecture

---

**Status**: ✅ Production-Ready  
**Last Updated**: June 2026
