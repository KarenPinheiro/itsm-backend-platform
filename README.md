\# ITSM Backend Platform



A Spring Boot backend simulating an enterprise IT service management (ITSM) system — incident tracking with SLA-driven deadlines, similar in spirit to a simplified ServiceNow.



\## Features

\- User and incident management with proper DTOs (no entity/password leakage in API responses)

\- Password hashing via BCrypt

\- JWT-based authentication (register, login, protected endpoints)

\- Global exception handling with clean, consistent JSON error responses

\- Independent scheduled job detecting SLA breaches every 60 seconds

\- Business-hours-aware SLA deadline calculation (9am-6pm, Mon-Fri) — deadlines correctly roll over weekends/nights instead of silently expiring during non-working hours



\## Tech Stack

Java 17, Spring Boot 3.4.1, Spring Security, Spring Data JPA, Hibernate, PostgreSQL, JWT (JJWT library), Lombok, Maven



\## Running Locally

1\. Set up a PostgreSQL database matching the config in `application.yml`

2\. Run `./mvnw clean compile` to build

3\. Run the app via `ItsmApplication.java` or `./mvnw spring-boot:run`

4\. Server starts on port 8081



\## API Overview

\- `POST /auth/register` — create a new user

\- `POST /auth/login` — returns a JWT token

\- `GET /incidents`, `POST /incidents` — incident management (requires Bearer token)

\- Full incident lifecycle: create, assign, update status, filter by status/priority/assignee



\## Status

Core functionality complete and manually verified end-to-end. Automated tests are the current known gap and next planned addition.

