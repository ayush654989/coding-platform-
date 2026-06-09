# Architecture

## Current MVP

The project is a single Spring Boot application:

- `controller`: REST API endpoints
- `service`: business logic and judge abstraction
- `repository`: Spring Data JPA database access
- `domain`: SQL-backed JPA entities
- `dto`: request and response objects
- `resources/static`: browser UI served by Spring Boot

## SQL Model

- `problems`: problem metadata, statement, formats, constraints, starter code
- `problem_tags`: tags for filtering/search
- `test_cases`: sample and hidden test cases
- `submissions`: submitted source code and verdicts

## Judge Design

`JudgeService` is intentionally isolated. The current implementation is a demo evaluator so the MVP can store submissions and return verdicts without executing untrusted code inside the Spring process.

For production, replace it with a sandbox runner:

- Compile and run code in Docker/firecracker/gVisor, not in the API JVM
- Enforce CPU, memory, file, and network limits
- Store hidden tests securely
- Queue submissions with Redis/RabbitMQ/Kafka
- Persist detailed per-test results

## Recommended Production Stack

- Backend: Spring Boot, Spring Security, Spring Data JPA
- Database: PostgreSQL or MySQL
- Judge workers: isolated containers
- Cache/queue: Redis or RabbitMQ
- Storage: S3-compatible bucket for large assets/logs
