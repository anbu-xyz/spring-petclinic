# AGENTS.md

## 1. Project Overview

A customised Spring PetClinic used as a startup-project template. It is a multi-module Maven project exposing a server-rendered web UI backed by a service layer. The UI renders HTML using the **JTE** template engine (not Thymeleaf/JSP).

---

## 2. Tech Stack and Architecture

| Concern | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2 |
| Templates | JTE 3.3 (`.jte` files, **not** Thymeleaf) |
| Persistence | Spring Data JPA + Hibernate |
| DB (default) | H2 (TCP mode, port 4000) |
| DB (prod) | PostgreSQL (profile `postgres`) |
| Schema mgmt | Liquibase (run by `PetClinicServiceContext`, **not** Spring auto-config) |
| Build | Maven (no wrapper; use `mvn`) |
| Tests | Spock + Groovy (service), JUnit 6 (UI) |
| CI | Jenkins (`Jenkinsfile` at root) and GitHub Actions (`.github/workflows/ci.yml`) |
| Lombok | Yes — `@Slf4j`, `@Builder`, `@Data`, `@RequiredArgsConstructor` throughout |

**Layered architecture (top → bottom):**
```
Controller  →  PetClinicServiceFacade  →  *Service  →  *Repository  →  DB
```
- `petclinic-ui` owns controllers and JTE templates.
- `petclinic-service` owns the facade, feature modules (services, entities, repositories), and Liquibase init.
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
│       ├── owner/           # OwnerService; internal/ holds entity and repository
│       ├── pet/             # PetService; internal/
│       ├── visit/           # VisitService; internal/
│       ├── vet/             # VetService; internal/
│       ├── shared/          # BaseEntity (open module)
│       └── config/          # PetClinicServiceContext, Liquibase runner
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

**Prerequisites:** JDK 25, Maven, a running H2 TCP server on port 4000.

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
- **`PetClinicServiceFacade` is the only public API** from `petclinic-service`. Do not use feature services or repositories from the UI (`ServiceAccessTest` enforces this).
- **Service feature modules (Spring Modulith):** each of `owner`, `pet`, `visit` and `vet` exposes only its `*Service`; entities and repositories stay in its `internal` package. Allowed dependencies are `owner` → `pet` → `visit`, declared in each `package-info.java`. Entities never cross modules, so pass DTOs. JPQL strings must not name another module's entity, because no architecture test can see it. `ModuleBoundaryTest` enforces the rest.
- **Lombok everywhere:** use `@Slf4j` for logging (not manual `LoggerFactory`), `@Builder` on DTOs, `@RequiredArgsConstructor` on Spring components. Existing DTOs and entities use `@Data`; do not add it to new classes unless an exception under *Java Mutability and State Management* applies.
- **JTE templates** (`*.jte`), not Thymeleaf. Every template parameter must be declared with `@param`. Use `@import` for any class used in the template. Pass `BindingResult` explicitly as a `@param` — Spring does not inject it automatically into JTE templates.
- **Validation errors:** controllers must add `bindingResult` to the model before returning the form view, and templates must declare `@param BindingResult bindingResult` to render errors.
- **Log validation errors at `WARN`** level (field name, rejected value, message) in every `if (result.hasErrors())` branch.
- **`@Builder.Default`** is required for collection fields on Lombok builders (e.g. `List<PetDto> pets`).

### Java Mutability and State Management

Follow these principles when creating or modifying Java classes:

1. **Immutable by default:** All instance variables must be `private final`, initialized through the constructor, unless they represent mutable object state or require a documented framework-specific exception.
2. **Single state variable:** Classes that require mutable state should encapsulate it in a single instance variable named `state`.
3. **Immutable state:** The State object should be immutable, preferably implemented as a Java record. State changes must replace the entire State instance rather than mutate individual fields.
4. **Controlled transitions:** All state modifications must happen through explicit methods that enforce business invariants. Never expose internal mutable state.
5. **Separation of concerns:** Keep immutable dependencies, configuration, and construction-time data outside the State object. State should contain only information that evolves during the object's lifecycle.
6. **Thread safety:** Do not assume a single state reference guarantees thread safety. Use appropriate synchronization or atomic operations when concurrent access is possible.
7. **Persistence compatibility:** For JPA/Hibernate entities, accommodate ORM requirements. Prefer encapsulated state and immutable state transitions where practical, but do not compromise persistence correctness to enforce the convention. Consider `@Embeddable` for persisted state and `@Version` for optimistic locking.
8. **Exceptions:** Additional mutable instance variables are permitted only when technically justified, such as ORM requirements, infrastructure concerns, or performance-sensitive implementations. Document the reason.
9. **Testing:** Test state transitions, business invariants, and observable behavior. Ensure state replacement is correctly detected and persisted when applicable.
10. **Consistency:** Apply these conventions consistently across the repository. Do not introduce unnecessary mutable fields or mutable collections.

**Core principle:** Minimize and centralize mutability. Every object should be immutable by default, with mutable state explicitly encapsulated and all state transitions controlled and predictable.

#### Accepted exceptions in this repository

- **`*Dto` classes** stay mutable (`@Data`) because Spring MVC form binding populates them through setters.
- **`*Entity` classes** keep non-final fields for JPA. They expose `@Getter` only: add an explicit method (such as `PetEntity.withDetails` or `attachVisits`) instead of a setter.
- **`Messages`** holds a static `volatile` message source because JTE templates cannot receive it by injection.

---

## 7. Testing Expectations

- **Service-layer tests** live in `petclinic-service/src/test/groovy/` and are written in **Spock**. Tests use a real in-memory H2 datasource via `DataSourceUtil`. Do not mock the datasource.
- **UI-layer tests** live in `petclinic-ui/src/test/java/` and use JUnit 6 / `@WebMvcTest`. Many existing tests are `@Disabled` pending fixes — do not re-enable them without verifying they pass.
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

