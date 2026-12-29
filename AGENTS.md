# AGENTS.md

## 1. Project Overview

A customised Spring PetClinic used as a startup-project template. It is a multi-module Maven project exposing a server-rendered web UI backed by a service layer. The UI renders HTML using the **JTE** template engine (not Thymeleaf/JSP).

---

## 2. Tech Stack and Architecture

| Concern | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5 |
| Templates | JTE 3.1 (`.jte` files, **not** Thymeleaf) |
| Persistence | Spring Data JPA + Hibernate |
| DB (default) | H2 (TCP mode, port 4000) |
| DB (prod) | PostgreSQL (profile `postgres`) |
| Schema mgmt | Liquibase (run by `PetClinicServiceContext`, **not** Spring auto-config) |
| Build | Maven (no wrapper; use `mvn`) |
| Tests | Spock + Groovy (service), JUnit 5 (UI) |
| CI | Jenkins (`Jenkinsfile` at root) |
| Lombok | Yes — `@Slf4j`, `@Builder`, `@Data`, `@RequiredArgsConstructor` throughout |

**Layered architecture (top → bottom):**
```
Controller  →  PetClinicServiceFacade  →  *Model  →  *Repository  →  DB
```
- `petclinic-ui` owns controllers and JTE templates.
- `petclinic-service` owns the facade, models, entities, repositories, and Liquibase init.
- `domain-objects` owns DTOs (`*Dto`) and domain value types (`Pet`, `Vet`, `Visit` records/enums).
- `utils-lib` owns shared utilities (`GlobalUtcClock`, `DataSourceWrapper`, etc.).

---

## 3. Repository Structure

```
spring-petclinic/
├── domain-objects/          # DTOs and domain model (no Spring, no JPA)
│   └── src/main/java/uk/anbu/spring/sample/petclinic/
│       ├── dto/             # *Dto classes (OwnerDto, PetDto, VisitDto, VetDto)
│       └── model/           # Value types: Pet.PetType, Vet.SpecialtyType, Visit record
├── petclinic-service/       # Service layer (Spring context, JPA entities, Liquibase)
│   └── src/main/java/.../service/
│       ├── PetClinicServiceFacade.java   # Single public API for the UI layer
│       └── internal/
│           ├── entity/      # JPA entities (*Entity) – never cross into petclinic-ui
│           ├── model/       # Business logic (*Model components)
│           ├── repository/  # Spring Data repositories
│           └── liquibase/   # Schema migration runner
├── petclinic-ui/            # Spring Boot application, controllers, templates
│   └── src/main/
│       ├── java/.../ui/system/controller/   # Spring MVC controllers
│       ├── resources/templates/             # JTE templates (*.jte)
│       │   ├── owners/
│       │   ├── pets/
│       │   └── vets/
│       └── resources/
│           ├── application.yaml             # Default config (H2)
│           └── application-postgres.properties
├── utils-lib/               # GlobalUtcClock, DataSourceWrapper, PropertySourceBuilder
└── src/checkstyle/          # Checkstyle rules (applied to all modules)
```

---

## 4. Setup and Development Commands

**Prerequisites:** Java 17, Maven, a running H2 TCP server on port 4000.

```bash
# Start H2 TCP server (required before running the app)
java -cp ~/.m2/repository/com/h2database/h2/<version>/h2-<version>.jar \
  org.h2.tools.Server -tcp -tcpPort 4000 -ifNotExists

# Build all modules (skip tests)
mvn clean install -DskipTests

# Run the UI application
mvn -pl petclinic-ui spring-boot:run

# Run with PostgreSQL profile
mvn -pl petclinic-ui spring-boot:run -Dspring-boot.run.profiles=postgres
```

**JTE development mode** is enabled by default (`gg.jte.developmentMode: true`), so templates reload on change without restart.

---

## 5. Build, Test, and Lint Workflow

```bash
# Full build + tests (what CI runs)
mvn clean test

# Run only service tests (Spock)
mvn -pl petclinic-service test

# Run only UI tests
mvn -pl petclinic-ui test

# Checkstyle (runs automatically on validate phase)
mvn checkstyle:check

# Build a single module after changing it
mvn -pl domain-objects install -DskipTests
mvn -pl petclinic-service install -DskipTests
```

**Checkstyle rules** (`src/checkstyle/checkstyle.xml`):
- No star imports (`AvoidStarImport`)
- No redundant or unused imports
- Correct modifier order
- Long literals must use `L` not `l`

Checkstyle failures **block the build** (`failsOnError=true`).

---

## 6. Coding Conventions and Style

- **DTOs only cross module boundaries.** Controllers receive/return `*Dto`; JPA `*Entity` classes must never be referenced in `petclinic-ui`.
- **`PetClinicServiceFacade` is the only public API** from `petclinic-service`. Do not call `*Model` or `*Repository` directly from the UI.
- **Lombok everywhere:** use `@Slf4j` for logging (not manual `LoggerFactory`), `@Builder` on DTOs, `@Data` on entities, `@RequiredArgsConstructor` on Spring components.
- **JTE templates** (`*.jte`), not Thymeleaf. Every template parameter must be declared with `@param`. Use `@import` for any class used in the template. Pass `BindingResult` explicitly as a `@param` — Spring does not inject it automatically into JTE templates.
- **Validation errors:** controllers must add `bindingResult` to the model before returning the form view, and templates must declare `@param BindingResult bindingResult` to render errors.
- **Log validation errors at `WARN`** level (field name, rejected value, message) in every `if (result.hasErrors())` branch.
- **`@Builder.Default`** is required for collection fields on Lombok builders (e.g. `List<PetDto> pets`).

---

## 7. Testing Expectations

- **Service-layer tests** live in `petclinic-service/src/test/groovy/` and are written in **Spock**. Tests use a real in-memory H2 datasource via `DataSourceUtil`. Do not mock the datasource.
- **UI-layer tests** live in `petclinic-ui/src/test/java/` and use JUnit 5 / `@WebMvcTest`. Many existing tests are `@Disabled` pending fixes — do not re-enable them without verifying they pass.
- New service behaviour → add a Spock `Specification` in `FacadeSpecification.groovy` or a new `*Specification.groovy` file.
- New controller behaviour → add a `@WebMvcTest` in `petclinic-ui/src/test/java/`.
- Do not add Spring Boot full-context (`@SpringBootTest`) tests without explicit instruction.

---

## 8. Safety Rules and Boundaries

- **Do not** reference `*Entity` classes in `petclinic-ui`. All cross-module data must use DTOs.
- **Do not** bypass `PetClinicServiceFacade` from controllers to call internal service beans directly.
- **Do not** enable Spring auto-configured Liquibase (`spring.liquibase.enabled` is intentionally `false`). Schema migration is managed by `LiquibaseDatabaseInitializer`.
- **Do not** change `spring.jpa.hibernate.ddl-auto` from `none`.
- **Do not** add `@SpringBootApplication` or `@ComponentScan` to `petclinic-service`; it bootstraps via `PetClinicServiceContext` (a plain `AnnotationConfigApplicationContext`).
- **Do not** commit secrets or real credentials; use environment variables (`POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASS`).

---

## 9. Common Pitfalls and Project-Specific Gotchas

- **JTE `@if` in HTML attribute names is forbidden.** Use smart attributes instead:
  ```
  ✗  @if(x) selected="selected" @endif
  ✓  selected="${condition}"
  ```
- **JTE template parameters are required.** If a controller doesn't put `bindingResult` in the model and the template declares `@param BindingResult bindingResult`, JTE throws a `NullPointerException` on unboxing (for primitive params like `boolean isNew`) or a `ClassCastException`. Always populate every declared `@param` in every code path that renders the template.
- **`Pet.PetType` vs `String` for the types list.** The `@ModelAttribute("types")` in `PetController` returns `Collection<Pet.PetType>`. The pet form template expects `List<String>`. Always convert via `prepareFormModel()` before returning the form view.
- **`VisitEntity` must not reach the UI.** The `@ModelAttribute("visit")` in `VisitController` must return a `VisitDto`, not a `VisitEntity`.
- **H2 TCP server must be running** before starting the app. The app does not start an embedded H2; it connects to `jdbc:h2:tcp://localhost:4000/testdb`.
- **`@Builder` on Lombok `@Data` classes** requires `@NoArgsConstructor` and `@AllArgsConstructor` to co-exist or Spring binding will fail.
- **Checkstyle runs on `validate` phase**, so it fires even during `mvn compile`. Fix import issues before they cascade.

---

## 10. When to Ask for Human Confirmation

Ask before:
- **Changing the database schema** (adding/modifying Liquibase changesets in `petclinic-service/src/main/resources/db/`).
- **Upgrading Spring Boot** or JTE major/minor versions.
- **Moving classes between modules** (e.g. pulling an entity into `domain-objects`).
- **Re-enabling disabled tests** (`@Disabled`) — they may be disabled for a known reason.
- **Changing `application.yaml`** datasource URL, Liquibase settings, or JTE mode in a way that affects all environments.
- **Adding a new Maven module** to the reactor build.

