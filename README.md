# Event Registration Management System – Backend

A RESTful backend application for an Event Registration Management System, developed using Spring Boot, Spring Security, MongoDB, and JWT authentication.

The backend provides APIs for authentication, event management, and event registrations, with role-based access control for USER and ORGANIZER accounts.

## Live Application

**Frontend:** https://event-registration-management-syste-three.vercel.app

## Live API

https://eventregistrationmanagementsystem-api.onrender.com

**Health Check:**

https://eventregistrationmanagementsystem-api.onrender.com/actuator/health

## Tech Stack

- Java
- Spring Boot
- Spring Web
- Spring Data MongoDB
- Spring Security
- JWT Authentication
- Jakarta Bean Validation
- MongoDB Atlas
- Maven
- Docker
- Render

## Features

### Authentication
- User signup.
- User and organizer login.
- JWT-based authentication.
- Password-based authentication.
- Role-based authorization.

### Event Management
- Retrieve available events.
- View event details.
- Create events.
- Update event details.
- Delete events.
- Organizer ownership validation.

### Registration Management
- Register for events.
- View personal registrations.
- View all registrations (organizer).
- View registrations for a particular event.
- Event capacity validation.

## API Documentation

Detailed API endpoint documentation, including HTTP methods, access permissions, and request examples, is available in [API_ENDPOINTS.md](API_ENDPOINTS.md).

## Installation and Setup

### Prerequisites

- Java Development Kit
- Maven
- MongoDB Atlas account or accessible MongoDB instance
- Git

### Steps

1. Clone the repository.
2. Navigate to the backend project directory.
3. Configure the required environment variables.

Example configuration:

```properties
MONGODB_URI=your_mongodb_connection_string
JWT_SECRET=your_jwt_secret
CORS_ALLOWED_ORIGINS=http://localhost:5173,https://event-registration-management-syste-three.vercel.app
```

Use the actual environment variable names expected by the application. Never commit real credentials or secrets.

4. Build the project:

```bash
mvn clean install
```

5. Run the application:

```bash
mvn spring-boot:run
```

The backend runs on:

`http://localhost:8080`

## Deployment

The backend is deployed on Render as a Docker Web Service.

MongoDB Atlas is used for cloud database hosting.

## Security

- JWT-based authentication.
- Role-based endpoint authorization.
- Password protection.
- Organizer ownership validation.
- CORS configuration.
- Environment-based secret management.