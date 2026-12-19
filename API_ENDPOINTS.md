# Event Registration Management System – API Documentation

**Base URL (Production):**

`https://eventregistrationmanagementsystem-api.onrender.com`

**Base URL (Local):**

`http://localhost:8080`

All protected endpoints require a JWT access token.

Include the token in the request header:

`Authorization: Bearer <JWT_TOKEN>`

---

## 1. General API

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/` | Public | Check whether the API is running |

## 2. Authentication APIs

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/signup` | Public | Register a new USER |
| POST | `/api/auth/login` | Public | Authenticate and obtain a JWT |

### Signup

**Request Body:**

```json
{
  "name": "Mia",
  "email": "mia@example.com",
  "password": "your_password"
}
```

### Login

**Request Body:**

```json
{
  "email": "mia@example.com",
  "password": "your_password"
}
```

---

## 3. Event APIs

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/events` | Authenticated | Retrieve available events |
| GET | `/api/events/{id}` | Authenticated | Retrieve event details |
| POST | `/api/events` | ORGANIZER | Create an event |
| PUT | `/api/events/{id}` | ORGANIZER | Update an event |
| DELETE | `/api/events/{id}` | ORGANIZER | Delete an event |

### Create Event

**Request Body:** Refer to the event DTO in the backend source code for the exact required fields.

### Update Event

**Request Body:** Uses the event update request structure defined by the backend.

---

## 4. Registration APIs

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/registrations` | USER | Register for an event |
| GET | `/api/registrations/my` | USER | Retrieve the current user's registrations |
| GET | `/api/registrations/all` | ORGANIZER | Retrieve all registrations |
| GET | `/api/registrations/event/{eventId}` | ORGANIZER | Retrieve registrations for a specific event |

### Register for an Event

**Request Body:** Refer to the registration request DTO in the backend source code for the exact required fields.

---

## 5. Health Check

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/actuator/health` | Public | Check application health (not listed in Swagger) |

**Production URL:**

`https://eventregistrationmanagementsystem-api.onrender.com/actuator/health`

---

## 6. Authorization Summary

| Feature | USER | ORGANIZER |
|---|---|---|
| Signup | Yes | No public organizer signup |
| Login | Yes | Yes |
| View events | Yes | Yes |
| Create events | No | Yes |
| Update events | No | Yes |
| Delete events | No | Yes |
| Register for events | Yes | No |
| View own registrations | Yes | No |
| View all registrations | No | Yes |
| View event registrations | No | Yes |

---

## Notes

- Public signup assigns the USER role.
- Organizer accounts are provisioned separately.
- Protected endpoints require JWT authentication.
- Request validation and authorization are enforced by the backend.
- Actual request and response structures are defined by the corresponding DTOs in the source code.
