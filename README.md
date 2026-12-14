# User Service

This Spring Boot service manages users and companies in Recruiter App. It runs on port `8080` by default.

## What it does

- Handles candidate and recruiter registration, login, and user profiles.
- Manages company information and images.
- Checks company tax IDs through an external GUS SOAP service.
- Publishes notification events through Kafka using an outbox worker.

Its main HTTP endpoints are under `/api/v1/auth`, `/api/v1/user`, `/api/v1/company`, and `/api/v1/nip`.

## Dependencies

Java 21, PostgreSQL, Redis, MinIO, Keycloak, Kafka, Schema Registry, and Consul. This service uses the `recruiter-event-contract` Maven library for Kafka events. Install that library locally before building this service if it is not available from a Maven repository.

## Run locally

Start the required infrastructure, set the environment variables required by the active profile, then run:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

For macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`.

Shared settings and topic names are in [application.yml](src/main/resources/application.yml). Connection settings are in [application-local.yml](src/main/resources/application-local.yml); [application-dev.yml](src/main/resources/application-dev.yml) uses environment variables for deployment.
