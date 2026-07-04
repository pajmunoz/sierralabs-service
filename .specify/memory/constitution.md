<!--
SYNC IMPACT REPORT
==================
Version change: 1.0.0 → 1.0.1
Principles added:
  - I. Clean Architecture
  - II. BDD Testing
  - III. Programming Best Practices (SOLID, YAGNI, DRY)
  - IV. API First
  - V. Coverage & Quality Gates (JaCoCo)
Sections added:
  - Core Principles (×5)
  - Technology Stack
  - Development Workflow
  - Governance
Templates reviewed:
  - .specify/templates/plan-template.md       ✅ Constitution Check section aligns
  - .specify/templates/spec-template.md       ✅ BDD acceptance scenarios already present
  - .specify/templates/tasks-template.md      ✅ test-first task ordering aligns with principle II
Deferred TODOs:
  - RATIFICATION_DATE: first-time constitution; set to today 2026-06-27
-->

# SierraLabs Service Constitution

## Core Principles

### I. Clean Architecture *(NON-NEGOTIABLE)*

> **This principle admits no exceptions. Any violation is a blocker — no waiver, no deferral.**

All code MUST be organized following Robert C. Martin's Clean Architecture layers:

- **Entities** (`domain/`): Pure business objects and rules. Zero framework dependencies.
- **Use Cases** (`application/`): Application-specific business rules. Depend only on Entities.
- **Interface Adapters** (`adapters/`): Controllers, presenters, gateways. Convert data between
  use-case formats and external formats (HTTP, DB, etc.).
- **Frameworks & Drivers** (`infrastructure/`): Spring Boot wiring, JPA repositories, external
  clients. All framework code lives here.

Dependency rule: source-code dependencies MUST point inward only. Outer layers MAY depend on inner
layers; inner layers MUST NOT depend on outer layers. Any violation is a build-blocking defect.

### II. BDD Testing *(NON-NEGOTIABLE)*

> **This principle admits no exceptions. Skipping any step of the Red-Green-Refactor cycle is a
> blocker — no waiver, no deferral, no "we'll add tests later".**

All new behavior MUST be covered by tests written in the Given-When-Then (BDD) style before the
implementation code is written (Test-First / Red-Green-Refactor).

Three mandatory test levels:

- **Unit tests** (`src/test/java/.../unit/`): Validate individual classes/methods in isolation.
  Mocks allowed for collaborators.
- **Integration tests** (`src/test/java/.../integration/`): Validate interactions between layers
  (e.g., repository ↔ DB, service ↔ adapter). Use `@SpringBootTest` slices or Testcontainers.
- **Functional tests** (`src/test/java/.../functional/`): End-to-end scenarios driven by user
  stories. Exercise the full stack via HTTP (MockMvc or RestAssured).

Each test MUST include a Javadoc or comment with the BDD scenario it covers:

```java
// Given a registered user, When they request their profile, Then HTTP 200 with profile data
```

Tests written → tests fail (red) → implementation → tests pass (green) → refactor. Skipping any
step is a process violation.

### III. Programming Best Practices

All production code MUST comply with the following principles. Pull requests that violate them
MUST NOT be merged.

- **SOLID**:
  - *Single Responsibility*: Each class has one reason to change.
  - *Open/Closed*: Open for extension, closed for modification (use interfaces/abstractions).
  - *Liskov Substitution*: Subtypes MUST be substitutable for their base types.
  - *Interface Segregation*: No client MUST depend on methods it does not use.
  - *Dependency Inversion*: Depend on abstractions, not concrete implementations.
- **YAGNI** (You Aren't Gonna Need It): Do not implement functionality until it is required.
  Speculative generality is a defect.
- **DRY** (Don't Repeat Yourself): Every piece of knowledge MUST have a single, authoritative
  representation in the codebase. Duplication MUST be extracted or eliminated before merging.

### IV. API First

Every API feature MUST start with an OpenAPI 3.x contract before any implementation code is written.

Mandatory workflow:

1. Author or update the OpenAPI contract at `src/main/resources/openapi/api.yaml`.
2. Use `openapi-generator-maven-plugin` to generate server stubs and model classes. Generated code
   lives in `target/generated-sources/` and MUST NOT be hand-edited.
3. Implement the generated interfaces in the `adapters/` layer.
4. Contract changes require a version bump in the `info.version` field of `api.yaml`.

The OpenAPI contract is the single source of truth for the API. Documentation, tests, and client
SDKs MUST be derived from it — never written independently.

### V. Coverage & Quality Gates (JaCoCo) *(NON-NEGOTIABLE)*

All pull requests MUST pass the following JaCoCo coverage thresholds (enforced as a Maven build
failure via `jacoco-maven-plugin`):

| Metric | Minimum |
|--------|---------|
| Global line coverage | ≥ 80 % |
| Per-class line coverage | > 80 % |

JaCoCo reports MUST be generated on every CI build at `target/site/jacoco/`. No merge is allowed
when the build fails due to coverage gates. Exclusions (e.g., generated sources, DTOs) MUST be
declared explicitly in `pom.xml`/`build.gradle` and justified in the PR description.

## Technology Stack

- **Language**: Java 25
- **Framework**: Spring Boot 4.x (WebMVC + Data JPA)
- **Build tool**: Gradle
- **Database**: H2 (development/test); production DB TBD
- **Boilerplate reduction**: Lombok
- **Test runner**: JUnit 5 + JUnit Platform Launcher
- **Coverage**: JaCoCo Maven/Gradle plugin
- **API contract**: OpenAPI 3.x (`openapi-generator-maven-plugin` or Gradle equivalent)

## Development Workflow

1. **Spec first**: Feature specification with BDD acceptance scenarios (principle II).
2. **Contract first**: Update `api.yaml` and run the generator before writing adapters (principle IV).
3. **Test first**: Write failing tests for each acceptance scenario before implementation (principle II).
4. **Implement**: Follow layer boundaries (principle I) and SOLID/YAGNI/DRY (principle III).
5. **Coverage gate**: Run `./gradlew test jacocoTestReport jacocoTestCoverageVerification`. Build
   MUST pass (principle V).
6. **Review**: Peer review verifies compliance with all five principles.
7. **Merge**: Only after CI passes all gates (tests green + coverage thresholds met).

## Governance

This constitution supersedes all other implicit practices in the repository. Amendments require:

1. A written proposal describing the change and its rationale.
2. Review and approval from at least one other team member.
3. A version bump following semantic versioning (MAJOR / MINOR / PATCH per the rules below).
4. Update of the `LAST_AMENDED_DATE` field.

**Versioning policy**:
- MAJOR: A principle is removed, redefined, or made incompatible with prior behavior.
- MINOR: A new principle or section is added or materially expanded.
- PATCH: Clarifications, wording fixes, or non-semantic refinements.

All code reviews MUST explicitly verify compliance with the five Core Principles. Non-compliant
code MUST NOT be merged regardless of feature completeness.

**Version**: 1.0.1 | **Ratified**: 2026-06-27 | **Last Amended**: 2026-06-27
