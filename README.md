# Event Registration Management System – Backend

A RESTful backend for an Event Registration Management System, developed using Spring Boot, Spring Security, MongoDB, and JWT authentication.

## Live Deployment

- **Frontend:** https://event-registration-management-syste-three.vercel.app
- **Backend API:** https://eventregistrationmanagementsystem-api.onrender.com
- **Health Check:** https://eventregistrationmanagementsystem-api.onrender.com/actuator/health
- **Swagger UI:** https://eventregistrationmanagementsystem-api.onrender.com/swagger-ui/index.html

## Repositories Involved

- **Backend:** https://github.com/Hanshika42/EventRegistrationManagementSystem_API
- **Frontend:** https://github.com/Hanshika42/EventRegistrationManagementSystem-Frontend

## Technology Stack

- Java 17
- Spring Boot 3.5.16
- Spring Web
- Spring Security
- Spring Data MongoDB
- JWT Authentication
- Jakarta Bean Validation
- MongoDB Atlas
- Maven
- Docker
- Render

## Features

- User signup and USER/ORGANIZER login.
- JWT-based authentication and role-based authorization.
- Event creation, retrieval, updating, and deletion.
- Event registration and registration status management.
- Organizer access to event registrations.
- Prevention of duplicate registrations.
- Event capacity validation and automatic registration closure when capacity is reached.
- Persistent storage using MongoDB.

## User Roles

| Feature | USER | ORGANIZER |
|---|---|---|
| Signup | Yes | No public signup |
| Login | Yes | Yes |
| View events | Yes | Yes |
| Create and manage events | No | Yes |
| Register for events | Yes | No |
| View own registrations | Yes | No |
| View registrations | No | Yes |

Organizer accounts are provisioned separately.

## API Documentation

The backend provides 12 application endpoints covering authentication, event management, and registration management.

See [API_ENDPOINTS.md](API_ENDPOINTS.md) for endpoint details, access permissions, request examples, and response codes.

Interactive documentation: [Swagger UI](https://eventregistrationmanagementsystem-api.onrender.com/swagger-ui/index.html).

## Database

The application uses three MongoDB collections:

| Collection | Purpose |
|---|---|
| `users` | USER and ORGANIZER account information |
| `events` | Event details, capacity, and confirmed registration count |
| `registrations` | User registrations, status, and timestamps |

See [Collections.md](Collections.md) for the database structure, relationships, and workflow.

## Local Setup

### Prerequisites
- Java JDK 17 or later
- Maven
- MongoDB Atlas or an accessible MongoDB instance
- Git

### Run the application

1. Clone the repository:

```bash
git clone https://github.com/Hanshika42/EventRegistrationManagementSystem_API.git
```

2. Navigate to the backend directory:

```bash
cd EventRegistrationManagementSystem_API/backend
```

3. Configure the required MongoDB, JWT, and CORS environment variables according to the application configuration. Do not commit credentials or secrets.

4. Build the application:

```bash
mvn clean install
```

5. Start the application:

```bash
mvn spring-boot:run
```

The backend runs at `http://localhost:8080`.

## Deployment

- **Backend:** Render (Docker Web Service)
- **Frontend:** Vercel
- **Database:** MongoDB Atlas

The backend uses environment-based configuration for database connectivity and sensitive settings.

## Security and Error Handling

The application implements JWT authentication, password hashing, role-based authorization, organizer ownership validation, request validation, and CORS configuration.

Centralized exception handling returns appropriate HTTP responses, including:

| Status | Description |
|---|---|
| 400 | Invalid request or validation failure |
| 401 | Invalid credentials or authentication |
| 403 | Insufficient permissions |
| 404 | Resource not found |
| 409 | Duplicate registration, capacity reached, or event deletion conflict |

## Project Objective

To develop a secure, database-driven event registration system demonstrating REST API development, authentication, authorization, event management, registration handling, and deployment.
