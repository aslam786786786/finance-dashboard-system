# Finance Dashboard Backend

A Java Spring Boot backend for managing financial records with role-based access control (RBAC). It includes user management, record CRUD with advanced filtering, and a dedicated analytics engine for dashboard summaries.

## Stack
- Java 21 & Spring Boot 3.2.5
- Security: JWT-based stateless authentication
- Database: H2 (In-memory) with Spring Data JPA
- Documentation: Swagger UI / OpenAPI 3
- Testing: JUnit 5 & Mockito

## Quick Start

1. **Build & Run**:
   ```bash
   mvn spring-boot:run
   ```
2. **Interactive Docs**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
3. **Database Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:financedb`)

### Seeded Users
The app automatically seeds three test accounts:
- `admin` / `admin123` (Full system access)
- `analyst` / `analyst123` (Can create/edit records and view analytics)
- `viewer` / `viewer123` (Read-only access to records and analytics)

---

## Core Features & Design

### API Layer
- **Auth**: Public endpoints for login/registration. Registration defaults to the `VIEWER` role.
- **Users**: Admin-only management for roles, status (active/inactive), and deletion.
- **Records**: Full CRUD for income/expenses. Features include pagination, sorting, and multi-criteria filters (date range, category, keyword search).
- **Dashboard**: Dedicated aggregation endpoints for totals, category breakdowns, and monthly trends.

### Architecture & Access Control
The project follows a standard **Layered Architecture** (Controller -> Service -> Repository).

**Permissions** are handled via a Strategy pattern instead of complex Spring Security expressions. A central `AccessPolicy` defined per-role dictates what a user can see or do.
- **Admin**: Can do everything, including managing users and deleting records.
- **Analyst**: Can view everything and modify financial records, but cannot delete them or manage users.
- **Viewer**: Read-only access to the entire system.

### Data & Performance
- **Soft Deletes**: Records and Users are never hard-deleted from the DB; a `deleted` flag is used to preserve history.
- **Optimized Aggregations**: Dashboard calculations (sums, trends) are performed at the database level using JPQL/SQL aggregations rather than processing lists in Java memory.
- **Input Validation**: Strict schema validation on all inputs using Jakarta Bean Validation.

---

## Technical Decisions & Tradeoffs

1. **In-Memory H2**: Chosen for zero-setup portability. The JPA entities are database-agnostic; switching to PostgreSQL/MySQL only requires a change in `application.properties`.
2. **Strategy Pattern for RBAC**: Decided against `@PreAuthorize` annotations in favor of an explicit `AccessPolicy` interface. This centralizes the "who can do what" logic and makes it unit-testable without booting a full security context.
3. **Interface Segregation**: Service implementation is split into `Reader`, `Writer`, and `Summary` interfaces. This prevents "Leaky Abstractions" where a read-only controller accidentally gains access to write methods.
4. **Manual Mapping**: Used specialized Mapper components over libraries like MapStruct to keep the codebase transparent and avoid hidden "magic" during the evaluation process.
5. **No Refresh Tokens**: For this assessment, JWTs rotate on every login but don't include a refresh mechanism. In a production system, a shorter-lived access token + refresh token would be necessary for security.

## Testing
Run the suite with: `mvn test`

*Note: If you run tests in an IDE (like Eclipse/IntelliJ) using Java 21+, you may see a warning about "Dynamic Loading of Agents." This is a standard security warning in modern Java caused by Mockito/ByteBuddy and does not affect the correctness of the tests. It is silenced automatically when running via Maven.*

The project includes **41 unit tests** covering:
- Permission logic for all roles (now including restoration)
- Service-level business rules (duplicates, soft-deletes, restoration, etc.)
- Data aggregation and trend-merging logic

---

## Example Usage

### 1. Authenticate
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

### 2. Fetch Dashboard Summary
```bash
curl http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer <TOKEN_HERE>"
```

### 3. Filter Records
```bash
curl "http://localhost:8080/api/records?category=Salary&type=INCOME&page=0&size=10" \
  -H "Authorization: Bearer <TOKEN_HERE>"
```

### 4. Restore a Resource
```bash
# Restore a record (Admin or Analyst)
curl -X PATCH http://localhost:8080/api/records/{id}/restore \
  -H "Authorization: Bearer <TOKEN_HERE>"

# Restore a user (Admin only)
curl -X PATCH http://localhost:8080/api/users/{id}/restore \
  -H "Authorization: Bearer <TOKEN_HERE>"
```

## Role-Based Access Reference

| Feature | Admin | Analyst | Viewer |
| :--- | :--- | :--- | :--- |
| View Records/Dashboard | Yes | Yes | Yes |
| Create/Edit Records | Yes | Yes | - |
| Delete Records | Yes | - | - |
| Restore Records | Yes | Yes | - |
| Manage Users (Full) | Yes | - | - |
| Restore Users | Yes | - | - |

## Performance & Scalability
- **Pagination**: All list endpoints support `page`, `size`, `sortBy`, and `sortDir`.
- **Soft Delete**: Records are never permanently removed; they are flagged as `deleted` to preserve audit history and enable easy restoration.
- **REST Best Practices**: Uses proper HTTP verbs (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`) and consistent response envelopes.
