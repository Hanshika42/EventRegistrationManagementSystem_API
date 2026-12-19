# Event Registration Management System – API Documentation

## Base URLs

**Production:**
```text
https://eventregistrationmanagementsystem-api.onrender.com
```

**Local:**
```text
http://localhost:8080
```

All protected endpoints require JWT authentication.

Include the JWT access token in the request header:

```http
Authorization: Bearer <JWT_TOKEN>
```

---

## 1. General API

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/` | Public | Check whether the API is running |

---

## 2. Authentication APIs

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/signup` | Public | Register a new USER |
| POST | `/api/auth/login` | Public | Authenticate and obtain a JWT |

### Signup

**Endpoint:** `POST /api/auth/signup`

**Request Body:**

```json
{
  "name": "Mia",
  "email": "mia@example.com",
  "password": "your_password"
}
```

**Successful Response:** `201 Created`

A successful signup creates a USER account.

**Possible Error Responses:**

- `400 Bad Request` – Invalid signup details.
- `409 Conflict` – Email already registered.

### Login

**Endpoint:** `POST /api/auth/login`

**Request Body:**

```json
{
  "email": "mia@example.com",
  "password": "your_password"
}
```

**Successful Response:** `200 OK`

Returns authentication details, including the JWT access token and user role.

**Possible Error Responses:**

- `400 Bad Request` – Invalid request.
- `401 Unauthorized` – Invalid credentials.

---

## 3. Event APIs

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/events` | Authenticated | Retrieve all events |
| GET | `/api/events/{id}` | Authenticated | Retrieve event details |
| POST | `/api/events` | ORGANIZER | Create an event |
| PUT | `/api/events/{id}` | ORGANIZER | Update an existing event |
| DELETE | `/api/events/{id}` | ORGANIZER | Delete an event |

### Create Event

**Endpoint:** `POST /api/events`

**Access:** ORGANIZER only

**Request Body:**

```json
{
  "title": "Tech Conference",
  "description": "Annual technology conference",
  "location": "Chennai",
  "eventDate": "2027-01-15T10:00:00",
  "maxCapacity": 100
}
```

**Successful Response:** `201 Created`

The event is stored in the MongoDB database.

### Update Event

**Endpoint:** `PUT /api/events/{id}`

**Access:** ORGANIZER only

Uses the same event request structure as the create-event endpoint.

**Example Request Body:**

```json
{
  "title": "Updated Tech Conference",
  "description": "Updated conference details",
  "location": "Chennai",
  "eventDate": "2027-01-20T10:00:00",
  "maxCapacity": 120
}
```

**Successful Response:** `200 OK`

### Delete Event

**Endpoint:** `DELETE /api/events/{id}`

**Access:** ORGANIZER only

**Successful Response:** `204 No Content`

An event cannot be deleted if registrations already exist.

**Possible Error Responses:**

- `401 Unauthorized` – Missing or invalid JWT.
- `403 Forbidden` – User does not have ORGANIZER permissions.
- `404 Not Found` – Event does not exist.
- `409 Conflict` – Event has existing registrations and cannot be deleted.

---

## 4. Registration APIs

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/registrations` | USER | Register for an event |
| GET | `/api/registrations/my` | USER | Retrieve the logged-in user's registrations |
| GET | `/api/registrations/all` | ORGANIZER | Retrieve all registrations |
| GET | `/api/registrations/event/{eventId}` | ORGANIZER | Retrieve registrations for a specific event |

### Register for an Event

**Endpoint:** `POST /api/registrations`

**Access:** USER only

**Request Body:**

```json
{
  "eventId": 7
}
```

**Successful Response:** `201 Created`

The registration is stored in MongoDB, and the event's registered count is updated.

**Possible Error Responses:**

- `400 Bad Request` – Invalid registration details.
- `401 Unauthorized` – Missing or invalid JWT.
- `403 Forbidden` – User does not have USER permissions.
- `404 Not Found` – Event does not exist.
- `409 Conflict` – Duplicate registration or event capacity reached.

### View My Registrations

**Endpoint:** `GET /api/registrations/my`

**Access:** USER only

Returns registrations belonging to the currently authenticated user.

**Successful Response:** `200 OK`

### View All Registrations

**Endpoint:** `GET /api/registrations/all`

**Access:** ORGANIZER only

Returns all registrations.

**Successful Response:** `200 OK`

### View Registrations for an Event

**Endpoint:** `GET /api/registrations/event/{eventId}`

**Access:** ORGANIZER only

Returns registrations associated with the specified event.

**Successful Response:** `200 OK`

**Possible Error Response:**

- `404 Not Found` – Event does not exist.

---

## 5. Health Check

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/actuator/health` | Public | Check application health |

**Production URL:**

https://eventregistrationmanagementsystem-api.onrender.com/actuator/health

This endpoint is provided through Spring Boot Actuator and is separate from the 12 application endpoints documented in Swagger.

---

## 6. Authorization Summary

| Feature | USER | ORGANIZER |
|---|---|---|
| Public signup | Yes | No public organizer signup |
| Login | Yes | Yes |
| View events | Yes | Yes |
| View event details | Yes | Yes |
| Create events | No | Yes |
| Update events | No | Yes |
| Delete events | No | Yes |
| Register for events | Yes | No |
| View own registrations | Yes | No |
| View all registrations | No | Yes |
| View registrations for an event | No | Yes |

---

## 7. HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | Resource created successfully |
| 204 No Content | Resource deleted successfully |
| 400 Bad Request | Invalid request or validation failure |
| 401 Unauthorized | Missing or invalid JWT or invalid credentials |
| 403 Forbidden | Insufficient role permissions |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate registration, event capacity reached, or event has existing registrations |
| 500 Internal Server Error | Unexpected server-side error |

---

## Notes

- Public signup assigns the USER role.
- Organizer accounts are provisioned separately.
- Protected endpoints require JWT authentication.
- Role-based authorization is enforced by Spring Security.
- Request validation is handled by Jakarta Bean Validation.
- Event capacity is checked before accepting registrations.
- Registration and event information is stored in MongoDB.
- Actual request and response structures are defined by the corresponding backend DTOs.

For interactive API testing, refer to the Swagger UI:

https://eventregistrationmanagementsystem-api.onrender.com/swagger-ui/index.html
