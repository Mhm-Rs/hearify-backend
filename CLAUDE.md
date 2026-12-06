# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

Hearify backend: Java 21 + Spring Boot 3 REST API backed by MySQL, exposing music-streaming data (artists, albums, tracks, playlists, favorites, users). Base API path is `/v1/api`. Swagger UI is available at `/swagger-ui/index.html` and OpenAPI JSON at `/v3/api-docs`.

Note: `mvnw`/`mvnw.cmd`/`.mvn` are gitignored and not present in this checkout — use the system-installed `mvn` for all commands below, not `./mvnw`.

## Commands

- Build: `mvn clean package`
- Run locally (requires MySQL reachable per `application.yml`): `mvn spring-boot:run` — starts on port 5000
- Run all tests: `mvn test`
- Run a single test class: `mvn test -Dtest=DatabaseConnectionTest`
- Format code (Google Java Format via Spotless, enforced by the `spotless-maven-plugin` in `pom.xml`): `mvn spotless:apply`; check formatting only with `mvn spotless:check`
- Full stack via Docker: `docker compose up -d --build` — starts MySQL (port 3307→3306) and the backend (port 5001→5000); stop with `docker compose down`
- MySQL-only via Docker (for local backend runs): remove/comment the `backend` service from `docker-compose.yml`, then `docker compose up --build`

### Database tests

`DatabaseConnectionTest` is a `@SpringBootTest` that opens a real DB connection. It's gated by `@EnabledIfSystemProperty(named = "skip.database.test", matches = "false")`, so it's skipped unless that system property is explicitly set to `false`, e.g.:
`mvn test -Dtest=DatabaseConnectionTest -Dskip.database.test=false`

## Architecture

### Package-by-feature layering

Code under `src/main/java/com/rxhms/hearify/` is organized by domain feature (`album`, `artist`, `favorite`, `playlist`, `track`, `user`), not by technical layer. Each feature package follows the same internal shape:

```
<feature>/
  <Feature>Controller.java        # REST endpoints, @RestController, maps to DTOs only
  business/
    <Feature>.java                # @Entity (JPA) + business/domain object
    <Feature>Service.java         # business logic, talks to the repository, throws Hearify*Exception
    <Feature>Mapper.java           # @Component, converts entity <-> DTO (builder pattern), may depend on other features' mappers
  dto/
    <Feature>Dto.java, <Feature>...Dto.java  # request/response shapes, @Builder
  repository/
    <Feature>Repository.java      # extends JpaRepository
```

Controllers never touch entities directly — they call the Service for domain objects, then the Mapper to produce DTOs. Cross-feature composition happens at the mapper level (e.g. `TrackMapper` depends on `ArtistMapper` to nest artist data inside a track DTO).

Not every feature has its own Controller (e.g. `favorite` is composed into `user`/other flows rather than exposing its own top-level endpoints) — check for an existing controller in the feature package before assuming one is needed.

### Error handling

Custom exceptions live in `exception/` and extend the abstract `HearifyException` (`exception/HearifyException.java`), which supports `MessageFormat`-style templated messages, e.g. `new HearifyNotFoundException("The track with id {0} could not be found.", id)`. Each exception carries a `code` used in the error response body.

`HearifyExceptionHandler` (`@RestControllerAdvice`) maps these to HTTP responses:
- `HearifyNotFoundException` → 404
- `HearifyBadRequestException` → 400
- `MethodArgumentNotValidException` (bean validation failures) → 400 with a field→message map

When adding a new failure case, prefer throwing one of the existing `Hearify*Exception` types (or adding a new one following the same pattern) rather than returning nulls or raw Spring exceptions.

### Shared constants

`constants/HearifyConstants.java` holds cross-feature constants (e.g. `INTERNAL_SERVER_ERROR` swagger description text, `RANDOM_SIZE`, `DEFAULT_ALBUM_COVER`). Add shared literals here rather than duplicating them per feature.

### Entities and composite keys

Entities use Lombok (`@Data`/`@Getter`/`@Setter`, `@Builder`, `@NoArgsConstructor`/`@AllArgsConstructor`) rather than hand-written boilerplate. `Favorite` uses a composite primary key via an `@Embeddable` id class (`FavoriteId`) — follow this pattern for any other many-to-many join entities.

### Configuration

`src/main/resources/application.yml` reads datasource and other settings from environment variables with local-dev defaults (e.g. `${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3307/hearifydb}`). The `spring-dotenv` dependency loads a local `.env` file (gitignored) when running outside Docker. `hibernate.ddl-auto` is `update`, and `sql/dump.sql` + `sql/init.sql` seed the MySQL container on first boot via Docker's `docker-entrypoint-initdb.d`.

Local run uses port 5000; the Dockerized backend maps host port 5001 to the same internal port 5000.
