# Event Registration Management System

A Spring Boot REST API for managing events and user registrations with JWT authentication, role-based access control, and PostgreSQL database integration.

## Live Deployment

- **Backend API:** https://eventregistrationmanagementsystem-api.onrender.com/
- **Health Check:** https://eventregistrationmanagementsystem-api.onrender.com/actuator/health

## Technology Stack

- Java 17
- Spring Boot 3.5
- Spring Security and JWT
- Spring Data JPA
- PostgreSQL
- Maven
- Docker
- Render

## Features

- User signup and login with JWT authentication.
- Role-based access for USER and ORGANIZER.
- Event creation, updating, deletion, and viewing.
- Event registration and registration status tracking.
- Duplicate registration prevention.
- Event capacity management.
- Organizer ownership verification.
- PostgreSQL data persistence.
- Secure password hashing using BCrypt.

## User Roles

| Role | Permissions |
|---|---|
| USER | Signup, login, view events, register for events, view own registrations. |
| ORGANIZER | Create, update, delete own events, and view registrations. |

Public signup creates USER accounts only. Organizer accounts require trusted administrative provisioning.

## API Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/signup` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/events` | Authenticated |
| GET | `/api/events/{id}` | Authenticated |
| POST | `/api/events` | ORGANIZER |
| PUT | `/api/events/{id}` | ORGANIZER |
| DELETE | `/api/events/{id}` | ORGANIZER |
| POST | `/api/registrations` | USER |
| GET | `/api/registrations/my` | USER |
| GET | `/api/registrations/all` | ORGANIZER |
| GET | `/api/registrations/event/{eventId}` | ORGANIZER |
| GET | `/actuator/health` | Public |

Protected endpoints require a valid JWT token:

`Authorization: Bearer <JWT_TOKEN>`

## Database

The application uses PostgreSQL with three main entities:

- **Users:** Account details, email, encrypted password hash, and role.
- **Events:** Event details, capacity, date, location, and organizer.
- **Registrations:** User registrations, event references, status, and timestamp.

A unique constraint prevents duplicate registrations. Pessimistic locking helps prevent registrations from exceeding event capacity.

## Local Setup

**Prerequisites:** JDK 17, PostgreSQL, Maven, and Git.

Configure these environment variables:

```env
DB_URL=jdbc:postgresql://localhost:5432/event_registration
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_random_secret
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

Run the application on Windows:

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

Local API: `http://localhost:8080`

## Deployment

The backend is deployed on Render using Docker and connected to a managed PostgreSQL database.

Required Render environment variables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_MS`
- `CORS_ALLOWED_ORIGINS`

Database credentials and JWT secrets are configured through Render environment variables and must never be committed to GitHub.

## Security

- BCrypt password hashing.
- JWT-based stateless authentication.
- Role-based endpoint authorization.
- Organizer ownership validation.
- Environment-based secret management.
- CORS origin restrictions.

---

**Project:** Event Registration Management System  
**Backend:** Spring Boot REST API  
**Database:** PostgreSQL  
**Deployment:** Render
