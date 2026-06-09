# Coding Platform

A LeetCode/GFG-style coding practice MVP built with Java, Spring Boot, and a SQL database.

## Features

- Problem catalog with difficulty, tags, constraints, examples, and test cases
- Submission API with language, source code, status, runtime, and memory fields
- SQL persistence through Spring Data JPA
- H2 SQL database for local development
- Static frontend served by Spring Boot
- Seeded problems on startup
- Replaceable judge service for future secure code execution

## Run Locally

Install Maven, then run:

```powershell
mvn spring-boot:run
```

Open:

- App: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`

H2 settings:

- JDBC URL: `jdbc:h2:mem:coding_platform`
- Username: `sa`
- Password: leave blank

## API

```text
GET    /api/problems
GET    /api/problems/{slug}
POST   /api/submissions
GET    /api/submissions/recent
GET    /api/stats/overview
```

## Switching To MySQL

Add the MySQL driver in `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

Then update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/coding_platform
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

## Next Build Steps

1. Add authentication with Spring Security.
2. Add admin problem creation and editorial pages.
3. Replace the demo judge with a Docker-based sandbox runner.
4. Add contests, leaderboards, streaks, and discussion threads.
