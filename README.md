# Event Registration Management System — FSD-07

Spring Boot REST API for event creation and registration, using JWT authentication, role-based access control, and PostgreSQL persistence.

## Technology stack
- Java 21, Spring Boot 3.5, Spring Web, Spring Security
- Spring Data JPA, Bean Validation, Spring Boot Actuator
- PostgreSQL, Maven, JJWT
- Docker (Render deployment)

## Roles and permissions
| Role | Permissions |
|---|---|
| USER | Sign up, log in, view events, register for an event, view own registration status |
| ORGANIZER | Log in, create/update/delete own events, view registrations |

Public signup always creates a `USER`. Organizer accounts must be provisioned by a trusted administrator directly in the database or through a separately secured administrative process. Never expose organizer role assignment in public signup.

## API endpoints
All endpoints except signup, login, and the health check require a valid `Authorization: Bearer <JWT>` token.

| Method | Endpoint | Permission | Purpose |
|---|---|---|---|
| POST | `/api/auth/signup` | Public | Create USER account |
| POST | `/api/auth/login` | Public | Authenticate and receive JWT |
| GET | `/api/events` | Authenticated | List events and current capacity |
| GET | `/api/events/{id}` | Authenticated | Get event details |
| POST | `/api/events` | ORGANIZER | Create event |
| PUT | `/api/events/{id}` | ORGANIZER (owner) | Update own event |
| DELETE | `/api/events/{id}` | ORGANIZER (owner) | Delete own event if no registrations exist |
| POST | `/api/registrations` | USER | Register using `{ "eventId": 1 }` |
| GET | `/api/registrations/my` | USER | View own registrations/status |
| GET | `/api/registrations/all` | ORGANIZER | View all registrations |
| GET | `/api/registrations/event/{eventId}` | ORGANIZER | View registrations for an event |
| GET | `/actuator/health` | Public | Render health check |

## Database schema
- `users`: id, name, email (unique), password hash, role, created timestamp.
- `events`: id, title, description, location, event date, maximum capacity, organizer foreign key, created timestamp.
- `registrations`: id, event foreign key, user foreign key, status, registration timestamp. A unique constraint prevents a user registering for the same event more than once.

Relationships: one organizer can own many events; one event can have many registrations; one user can have many registrations.

## Business rules
- Event and registration records are persisted in PostgreSQL.
- A user can register only once for an event.
- Registration is rejected when confirmed registrations reach event capacity.
- Registration obtains a pessimistic database lock on the event row before checking capacity, preventing concurrent requests from exceeding capacity.
- An organizer can update or delete only events they own.
- An event with registrations cannot be deleted.

## Local setup
Requirements: JDK 21, PostgreSQL, Git.

Create a PostgreSQL database and set the following environment variables before running:

```text
DB_URL=jdbc:postgresql://localhost:5432/event_registration
DB_USERNAME=your_database_user
DB_PASSWORD=your_database_password
JWT_SECRET=replace_with_a_random_secret_at_least_32_bytes_long
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

Run on Windows:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Run on macOS/Linux:

```bash
./mvnw clean test
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080` by default. Health check: `http://localhost:8080/actuator/health`.

## Render deployment (Docker web service)
1. Create a PostgreSQL database on Render.
2. Create a Web Service from the GitHub repository and select Docker as the runtime.
3. Set the Docker build context/root directory to the folder containing this `Dockerfile` and `pom.xml` (the inner `eventregisteration` project directory in the supplied ZIP layout).
4. Add environment variables to the Render web service:
   - `DB_URL`: JDBC URL using the Render PostgreSQL internal hostname, e.g. `jdbc:postgresql://HOST:5432/DATABASE`.
   - `DB_USERNAME`: Render database username.
   - `DB_PASSWORD`: Render database password.
   - `JWT_SECRET`: securely generated random value of at least 32 bytes.
   - `JWT_EXPIRATION_MS`: `86400000` (or chosen expiry in milliseconds).
   - `CORS_ALLOWED_ORIGINS`: deployed frontend origin(s), comma-separated, with no trailing slash.
5. Deploy and verify `/actuator/health` returns `{"status":"UP"}`.
6. Test signup, login, event creation, registration, and capacity enforcement against the deployed database.

Do not commit database credentials or JWT secrets. Use Render's internal database connection details when the web service and database are in the same Render region.

## Deployment URLs
- Backend: add the deployed Render URL here.
- Frontend: add the deployed frontend URL here.
