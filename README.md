# ApiServer-Public (Demo)

This repository is a sanitized, public demo of a private Spring Boot API project. It mirrors the original architecture and API design (controllers, services, repositories), but replaces all sensitive business logic, secrets, and external integrations with safe mock implementations.

📌 **Note**:  
The private version of this project powers one of my personal projects — a Minecraft mod available here: [SkyblockCollectionTracker](https://github.com/ChindeaYTB/SkyblockCollectionTracker).  
This public demo exists purely to showcase the structure and code quality of the backend while keeping all sensitive logic and secrets private.

---

What’s included
- Same package layout and coding patterns as the private codebase
  - Controllers (endpoints preserved)
  - Services/managers (dummy logic)
    - hypixel_managers package (sanitized mocks: ProfileManager, CollectionManager) to mirror original structure
    - bazaarprices package (sanitized mock: HypixelBazaarFetcher) to mirror original structure
  - Repository interfaces (backed by a "fake" PostgreSQL using H2 in PostgreSQL compatibility mode)
  - Entities (minimal fields to run)
  - Simple in-memory no-op rate limiter
- No real keys, tokens, credentials, or certificates
  - JWT signing/verification is removed in favor of static/mock tokens
  - External API calls (e.g. Hypixel) replaced with dummy JSON
- Developer-friendly run setup with environment variables and a Postgres-like demo database

Sensitive data policy
- application.properties uses environment variables and defaults only. No real secrets are committed.
- .env.example is provided; copy to .env locally and fill in values as needed. Never commit your .env.
- .gitignore excludes .env, key/cert files (.pem, .key, .jks, etc.).
- Any private/public keys from the original project have been removed.

Quick start
1. Requirements: Java 17+, Maven 3.9+
2. Copy .env.example to .env and adjust as desired (or rely on defaults)
3. Build and run
   - Windows PowerShell:
     - mvnw.cmd spring-boot:run
   - Or via Maven:
     - mvnw.cmd clean package
     - java -jar target/ApiServer-Public-0.0.1-SNAPSHOT.jar
4. Database: "Fake" PostgreSQL via H2 (PostgreSQL mode)
   - The app uses H2 configured with MODE=PostgreSQL to emulate Postgres behavior without a running Postgres server.
   - H2 console (optional): http://localhost:8080/h2-console
     - JDBC URL: jdbc:h2:mem:demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
     - Username: sa (default)

API highlights (demo responses)
- GET /v2/get-token
  - Headers: X-UUID
  - Returns a mock token tied to the UUID; persisted in the fake Postgres for 24h
- GET /v2/get-collections
  - Headers: X-GAME-VERSION
  - Returns a demo set of collections
- GET /v2/hypixelapi
  - Headers: Authorization: Bearer <mock>, X-UUID, X-COLLECTION, X-SOURCE
  - Returns a dummy JSON object instead of calling the real Hypixel API
- GET /v2/npc-prices
  - Returns a small static price map
- GET /v2/bazaar-prices
  - Headers: Authorization: Bearer <mock>, X-UUID, X-COLLECTION, X-TYPE
  - Returns demo bazaar price data and/or recipe information
- Admin endpoints under /v2 (demo)
  - Require Authorization header containing a Base64-encoded admin token that matches ADMIN_TOKEN

Configuration
- See src/main/resources/application.properties for environment-variable placeholders
- See .env.example for sample environment
- Defaults use a Postgres-like H2 setup (no external services required)

Running against a real PostgreSQL (optional)
- Change your .env to use a postgres JDBC URL, e.g.:
  - SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/apiserver
  - SPRING_DATASOURCE_USERNAME=postgres
  - SPRING_DATASOURCE_PASSWORD=secret
- Add the PostgreSQL driver dependency to pom.xml if you plan to run that way:
  
  <dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
  </dependency>

Notes about the private project
- The private version uses secure JWT keys, real tokens, PostgreSQL, and external APIs (e.g., Hypixel). Those are replaced here with safe mocks for demonstration only.
- The rate limiter and business rules in the real system are more sophisticated; this demo intentionally simplifies them.

Security & compliance
- No production credentials, keys, or certificates are present in this repository.
- If you add new integrations, use environment variables and never commit secrets.

License
- This repository is intended for portfolio/demonstration purposes.
