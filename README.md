# Event Registration Management System

A Spring Boot REST API for managing events and user registrations with JWT authentication, role-based access control, and MongoDB Atlas.

## Technology Stack

- Java 17
- Spring Boot 3.5.16
- Spring Security and JWT
- Spring Data MongoDB
- MongoDB Atlas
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
- Password hashing using BCrypt.
- MongoDB-backed persistence.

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

Protected endpoints require:

`Authorization: Bearer <JWT_TOKEN>`

Swagger UI (when deployed):

`/swagger-ui/index.html`

## Database

The application uses MongoDB Atlas with three collections:

- **users:** User account details, email, password hash, and role.
- **events:** Event details, capacity, date, location, and organizer reference.
- **registrations:** User and event references, status, and registration timestamp.

Numeric IDs are generated using a sequence counter stored in MongoDB.

## Local Setup

### Prerequisites

- JDK 17
- Git
- MongoDB Atlas account
- Maven (or the included Maven wrapper)

### Environment Variables

Configure the following variables in your environment:

```env
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster-url>/<database>?retryWrites=true&w=majority
JWT_SECRET=replace_with_a_secure_secret_of_at_least_32_characters
JWT_EXPIRATION_MS=86400000
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173
```

Never commit actual credentials or secrets.

### Run on Windows

From the backend directory:

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

API base URL:

`http://localhost:8080`

Health check:

`http://localhost:8080/actuator/health`

## Docker

The repository root contains the Dockerfile. Build from the repository root:

```bash
docker build -t event-registration-api .
```

Run locally:

```bash
docker run -p 8080:8080 \
  -e MONGODB_URI="your_atlas_connection_string" \
  -e JWT_SECRET="your_secure_secret" \
  event-registration-api
```

## Render Deployment

Create a new **Web Service** using the Git repository.

- Runtime: Docker
- Dockerfile Path: `./Dockerfile`
- Docker Build Context Directory: `.`
- Health Check Path: `/actuator/health`

Configure these environment variables in Render:

| Variable | Value |
|---|---|
| `MONGODB_URI` | MongoDB Atlas connection string |
| `JWT_SECRET` | Strong secret, minimum 32 characters |
| `JWT_EXPIRATION_MS` | `86400000` |
| `CORS_ALLOWED_ORIGINS` | Deployed frontend origin(s) |

Ensure your MongoDB Atlas network access allows connections from Render. For a quick initial deployment, Atlas can allow access from `0.0.0.0/0`; use appropriate network restrictions where practical.

## Security Notes

- Never commit MongoDB credentials or JWT secrets.
- Use HTTPS for deployed services.
- Configure CORS with the actual frontend origin.
- Use a strong JWT signing secret.
- Keep database credentials in Render environment variables.

## Project Structure

```text
EventRegistrationManagementSystem_API/
├── Dockerfile
├── .dockerignore
├── .gitignore
├── README.md
└── backend/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/
        │   └── resources/
        └── test/
```

## Deployment Information

Backend deployment: Render  
Database: MongoDB Atlas  
Containerization: Docker  
Java version: 17
