# Event Registration Management System (FSD-07)

Backend REST API built with Spring Boot, Spring Security (JWT), Spring Data JPA, and PostgreSQL.

## Tech Stack
- Java 21, Spring Boot, Spring Web, Spring Security, Spring Data JPA, Bean Validation
- JWT (`jjwt`), PostgreSQL, Maven

## Roles & Permissions
- `USER`: Register/login, view events with live capacity, register for available events, view own registrations.
- `ORGANIZER`: Login, create/update/delete events with capacity limits, view event registrations.

## API Endpoints
- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/events`, `GET /api/events/{id}`
- `POST /api/events`, `PUT /api/events/{id}`, `DELETE /api/events/{id}` (`ORGANIZER`)
- `POST /api/registrations`, `GET /api/registrations/my` (`USER`)
- `GET /api/registrations/all`, `GET /api/registrations/event/{eventId}` (`ORGANIZER`)

## Local Run
Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`, then run:
`./mvnw spring-boot:run`
