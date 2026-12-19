# Event Registration Management System – Backend

A RESTful backend application for an Event Registration Management System, developed using Spring Boot, Spring Security, MongoDB, and JWT authentication.

The application provides APIs for user authentication, event management, and event registrations, with role-based access control for USER and ORGANIZER accounts.

---

## 1. Live Application

**Frontend:**

https://event-registration-management-syste-three.vercel.app

**Backend API:**

https://eventregistrationmanagementsystem-api.onrender.com

**Health Check:**

https://eventregistrationmanagementsystem-api.onrender.com/actuator/health

**Swagger UI:**

https://eventregistrationmanagementsystem-api.onrender.com/swagger-ui/index.html

**OpenAPI Documentation:**

https://eventregistrationmanagementsystem-api.onrender.com/v3/api-docs

---

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language and compilation target |
| Spring Boot 3.5.16 | Backend application framework |
| Spring Web | REST API development |
| Spring Data MongoDB | Database operations |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| Jakarta Bean Validation | Request validation |
| MongoDB Atlas | Cloud database |
| Maven | Build and dependency management |
| Docker | Application containerization |
| Render | Backend deployment |
| Vercel | Frontend deployment |

---

## 3. Features

### Authentication and Authorization

- User signup.
- User and organizer login.
- JWT-based authentication.
- Secure password handling.
- Role-based authorization.
- Protected REST API endpoints.

### Event Management

- Retrieve all events.
- View individual event details.
- Create events.
- Update existing events.
- Delete events when permitted.
- Organizer ownership validation.
- Event capacity management.

### Registration Management

- Register for events.
- View personal registrations.
- View all registrations as an organizer.
- View registrations for a specific event.
- Prevent duplicate registrations.
- Validate event capacity.
- Automatically prevent further registrations when capacity is reached.
- Maintain registration counts in the database.

---

## 4. User Roles and Permissions

The application supports two roles.

| Feature | USER | ORGANIZER |
|---|---|---|
| Signup | Yes | No public organizer signup |
| Login | Yes | Yes |
| View events | Yes | Yes |
| View event details | Yes | Yes |
| Create events | No | Yes |
| Update events | No | Yes |
| Delete events | No | Yes |
| Register for events | Yes | No |
| View own registrations | Yes | No |
| View all registrations | No | Yes |
| View event registrations | No | Yes |

Public signup creates USER accounts. Organizer accounts are provisioned separately.

---

## 5. API Documentation

The backend exposes 12 application endpoints for authentication, event management, and registration management.

Detailed API documentation, including HTTP methods, access permissions, request examples, and response status codes, is available in:

[API_ENDPOINTS.md](API_ENDPOINTS.md)

Interactive API documentation is available through Swagger:

https://eventregistrationmanagementsystem-api.onrender.com/swagger-ui/index.html

---

## 6. Database Design

The application uses MongoDB with three main collections.

| Collection | Purpose |
|---|---|
| `users` | Stores USER and ORGANIZER account information. |
| `events` | Stores event details, organizer references, capacity, and registration counts. |
| `registrations` | Stores event registration details, user references, status, and timestamps. |

The collections maintain logical relationships through document references.

Detailed database documentation, including collection descriptions, the ER diagram, relationships, and application workflows, is available in:

[Collections.md](Collections.md)

---

## 7. Installation and Local Setup

### Prerequisites

- Java JDK 17 or later.
- Apache Maven.
- MongoDB Atlas account or an accessible MongoDB instance.
- Git.

### Step 1: Clone the Repository

```bash
git clone https://github.com/Hanshika42/EventRegistrationManagementSystem_API.git
```

### Step 2: Navigate to the Backend Directory

```bash
cd EventRegistrationManagementSystem_API/backend
```

### Step 3: Configure Environment Variables

Configure the environment variables required by the application.

Example:

```properties
MONGODB_URI=your_mongodb_connection_string
JWT_SECRET=your_jwt_secret
CORS_ALLOWED_ORIGINS=http://localhost:5173,https://event-registration-management-syste-three.vercel.app
```

Replace the example values with your own configuration.

The environment variable names must match those referenced in the application's configuration files.

Do not commit actual database credentials, passwords, or JWT secrets to the repository.

### Step 4: Build the Application

```bash
mvn clean install
```

### Step 5: Run the Application

```bash
mvn spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

### Step 6: Access API Documentation

Open the following URL in a browser:

```text
http://localhost:8080/swagger-ui/index.html
```

---

## 8. Deployment

### Backend

The Spring Boot backend is deployed on Render as a Docker Web Service.

Production API:

https://eventregistrationmanagementsystem-api.onrender.com

### Frontend

The frontend is deployed on Vercel.

Production frontend:

https://event-registration-management-syste-three.vercel.app

### Database

MongoDB Atlas is used for cloud database hosting.

The backend connects to the configured MongoDB database using environment-based configuration.

---

## 9. Security

The application implements the following security measures:

- JWT-based authentication.
- Role-based endpoint authorization.
- Secure password hashing.
- Protected API endpoints.
- Organizer ownership validation.
- Request validation using Jakarta Bean Validation.
- CORS configuration.
- Environment-based management of sensitive configuration.
- Prevention of unauthorized event and registration operations.

---

## 10. Error Handling

The backend provides appropriate HTTP responses for common API errors.

| Status Code | Description |
|---|---|
| 400 | Invalid request or validation failure |
| 401 | Missing or invalid JWT or invalid credentials |
| 403 | Insufficient role permissions |
| 404 | Requested resource not found |
| 409 | Duplicate registration, capacity reached, or event has existing registrations |

Centralized exception handling is implemented to return structured error responses.

---

## 11. Project Repository

**GitHub Backend Repository:**

https://github.com/Hanshika42/EventRegistrationManagementSystem_API

The repository contains the Spring Boot backend source code, API documentation, database documentation, and deployment configuration.

---

## 12. Project Objective

The objective of this project is to develop a database-driven Event Registration Management System that supports secure user authentication, role-based event management, event registration, and capacity validation.

The application demonstrates REST API development, Spring Boot, Spring Security, JWT authentication, MongoDB integration, backend validation, and deployment of a full-stack application.
