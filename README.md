# Localizy

Barbershop discovery and appointment booking — built solo by **Yassine Hanini**, an independent developer in Morocco, building in public.

## Status

Currently validating with real barbershops in Casablanca: talking to 20 barbers, aiming for 3–5 shops using Localizy for real bookings on a 14-day free trial. Results will be published — even if zero, because that's the data.

## Tech stack

- Java 21
- Spring Boot 3.2.5 (Web, Security, Data JPA)
- Keycloak (authentication / JWT)
- MySQL

The codebase is a Spring Boot API with controllers, services, DTOs, JPA repositories and models for users, reservations and ratings, plus Keycloak-backed auth.

## Setup

Requirements: Java 21, Maven (wrapper included), MySQL, and a Keycloak instance.

Configuration lives in `src/main/resources/application.properties`. Secrets are read from environment variables — never commit real values:

| Environment variable | Purpose |
|---|---|
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `KEYCLOAK_ADMIN_USERNAME` | Keycloak admin username |
| `KEYCLOAK_ADMIN_PASSWORD` | Keycloak admin password |
| `KEYCLOAK_CLIENT_SECRET` | Keycloak client secret |

Set those variables, adjust the non-secret URLs/realm in `application.properties` for your environment, then run:

```bash
./mvnw spring-boot:run
```

## Building in public

This is a clean public copy of the project (no history, secrets via environment variables).

- Support / follow the build: https://www.hopeafrica.social/
- Transparency ledger: https://www.hopeafrica.social/transparency

Yassine Builds is a personal independent developer sponsorship platform — not a registered charity or non-profit. Support covers hosting, APIs, AI tools and learning, and every contribution is tracked publicly.
