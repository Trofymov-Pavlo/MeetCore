# Bank Appointment Manager API

## Project Overview
This is a Spring Boot REST API for managing bank appointments between advisors and clients.

## Tech Stack
- **Java 17**
- **Spring Boot 3.2.4**
- **Spring Security** (JWT Authentication)
- **Spring Data JPA**
- **PostgreSQL** (Main DB)
- **H2** (Test DB)
- **Lombok**
- **Springdoc OpenAPI** (Swagger)

## Main Endpoints

### Authentication
- `POST /api/auth/register`: Register (ROLE_CLIENT, ROLE_ADVISOR)
- `POST /api/auth/login`: Login and get JWT token

### Users
- `GET /api/users/me`: Get current user profile
- `GET /api/users/advisors`: List all advisors

### Availabilities (Advisors only)
- `POST /api/availabilities`: Create free slot
- `GET /api/availabilities/me`: View my slots
- `GET /api/availabilities/advisor/{id}`: View free slots for an advisor

### Appointments
- `POST /api/appointments`: Book a free slot (Client only)
- `GET /api/appointments/me`: View my appointments
- `DELETE /api/appointments/{id}/cancel`: Cancel an appointment

## Security
Endpoints are secured with JWT. 
Use `Authorization: Bearer <token>` in headers.
Role-based access is implemented for management tasks.

## Setup
1. Configure PostgreSQL in `application.yml`.
2. Run `./mvnw spring-boot:run`.
3. Access Swagger UI at `/swagger-ui.html`.
