# Event Registration Management System – Database Collections

## 1. Collections List

The application uses three MongoDB collections.

| Collection | Sample Data File | Purpose |
|---|---|---|
| `users` | [users.json](sample-data/users.json) | Stores account information for USER and ORGANIZER roles. |
| `events` | [events.json](sample-data/events.json) | Stores event details, organizer references, event capacity, and confirmed registration counts. |
| `registrations` | [registrations.json](sample-data/registrations.json) | Stores user registrations for events, including registration status and timestamps. |

## 2. Purpose of Collections

| Collection | Purpose |
|---|---|
| `users` | Stores account information for USER and ORGANIZER roles. |
| `events` | Stores event details, organizer references, event capacity, and confirmed registration counts. |
| `registrations` | Stores user registrations for events, including registration status and timestamps. |

## 3. ER Diagram

The following ER diagram represents the logical data structure and relationships between the MongoDB collections.

**PK – Primary Key**

**FK – Foreign Key / Document Reference**

```mermaid
erDiagram
    USERS {
        Long _id PK
        string name
        string email
        string passwordHash
        string role
        datetime createdAt
    }

    EVENTS {
        Long _id PK
        string title
        string description
        string location
        datetime eventDate
        int maxCapacity
        Long organizerId FK
        Long confirmedCount
        datetime createdAt
    }

    REGISTRATIONS {
        Long _id PK
        Long userId FK
        Long eventId FK
        string status
        datetime registeredAt
    }

    USERS ||--o{ EVENTS : organizes
    USERS ||--o{ REGISTRATIONS : makes
    EVENTS ||--o{ REGISTRATIONS : receives
```

*Note: PK identifies each document. FK identifies a field that references another collection's PK. These are logical references; MongoDB does not automatically enforce relational foreign-key constraints. The Java models use `Long` identifiers.*

## 4. Collection Relationships

| Relation | Cardinality | Reference Field | Description |
|---|---|---|---|
| USERS → EVENTS | 1:M | `events.organizerId` → `users._id` | One organizer can create multiple events. |
| USERS → REGISTRATIONS | 1:M | `registrations.userId` → `users._id` | One user can have multiple registrations. |
| EVENTS → REGISTRATIONS | 1:M | `registrations.eventId` → `events._id` | One event can have multiple registrations. |

### Key Identification

| Collection | Key | Field |
|---|---|---|
| users | PK | `_id` |
| events | PK | `_id` |
| events | FK | `organizerId` |
| registrations | PK | `_id` |
| registrations | FK | `userId` |
| registrations | FK | `eventId` |

## 5. Workflow

### USER Workflow

1. Register or log in to the application.
2. Browse the available events.
3. View event details and available capacity.
4. Register for an event.
5. View personal registrations and their status.

### ORGANIZER Workflow

1. Log in using organizer credentials.
2. Access the organizer dashboard.
3. Create new events.
4. View, update, and delete events.
5. View registrations associated with their events.

### SYSTEM Workflow

1. Authenticate users using JWT.
2. Verify role-based access permissions.
3. Validate event details and registration requests.
4. Check event capacity before accepting registrations.
5. Store registration information in the `registrations` collection.
6. Update the event's confirmed registration count.
7. Return the registration result to the frontend.

## 6. Database Design Notes

- MongoDB stores records as documents grouped into collections.
- Each collection has its own `_id` as its primary identifier.
- Java model identifiers use the `Long` data type.
- `organizerId`, `userId`, and `eventId` are references to documents in related collections.
- The application manages these references through backend logic.
- The `confirmedCount` field in the `events` collection tracks confirmed registrations.
- The API response uses `registeredCount` as a response field; it is not the persisted Event entity field.
- Registration capacity is validated before a registration is accepted.
- Role-based access control distinguishes USER and ORGANIZER operations.

## 7. Sample Data Files

Sample JSON files are maintained in the `sample-data/` directory:

- `sample-data/users.json`
- `sample-data/events.json`
- `sample-data/registrations.json`

These files are intended for development, testing, and demonstration. Ensure referenced user and event IDs exist before importing registration documents. Do not include real passwords, password hashes, JWTs, or database credentials in public sample files.