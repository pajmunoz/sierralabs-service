# Implementation Plan: Contact Registry

**Branch**: `001-contact-registry` | **Date**: 2026-06-27 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-contact-registry/spec.md`

## Summary

Build a REST API that allows an independent consultant or SME owner to register prospect contacts,
update their lifecycle status, and list/filter them by status. The implementation follows Clean
Architecture (domain → application → adapters → infrastructure), uses API First (OpenAPI contract
drives code generation), BDD Testing (Given-When-Then at three levels), SOLID/YAGNI/DRY, and
enforces JaCoCo coverage gates ≥ 80% as a build requirement.

## Technical Context

**Language/Version**: Java 25

**Primary Dependencies**: Spring Boot 4.x (WebMVC + Data JPA), Lombok, openapi-generator Gradle
plugin, JUnit 5, Mockito, AssertJ, JaCoCo

**Storage**: H2 file-mode (development/production v1), H2 in-memory (test)

**Testing**: JUnit 5 + AssertJ + Mockito; BDD style via `@DisplayName("Given … When … Then …")`;
three source sets: unit, integration, functional

**Target Platform**: JVM / Linux server (local for v1)

**Project Type**: REST web-service (single-user, no auth)

**Performance Goals**: Response time under 500 ms for all endpoints under single-user load (v1 only)

**Constraints**: Single-user v1; no auth; H2 file-mode persistence; page size fixed at 20

**Scale/Scope**: Hundreds of contacts maximum; single concurrent user

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Status |
|-----------|------|--------|
| **I. Clean Architecture** *(NON-NEGOTIABLE)* | Domain and application layers MUST have zero Spring/JPA imports. Dependency rule strictly enforced. | ✅ Architecture design respects inward-only dependencies |
| **II. BDD Testing** *(NON-NEGOTIABLE)* | Every behaviour MUST have a Given-When-Then test written before implementation. Three levels mandatory. | ✅ Quickstart and tasks will require tests-first for all stories |
| **III. SOLID / YAGNI / DRY** | No speculative features. Interfaces used at layer boundaries. No duplication. | ✅ v1 scope is minimal and clearly bounded |
| **IV. API First** | `api.yaml` contract written; `openapi-generator` configured before any adapter code. | ✅ Contract at `specs/001-contact-registry/contracts/api.yaml` |
| **V. JaCoCo Coverage** | Build MUST fail when per-class line ≤ 80% or global line < 80%. Generated sources excluded. | ✅ Thresholds will be declared in `build.gradle` |

**Post-design re-check**: ✅ All gates pass. No violations to track in Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-contact-registry/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/
│   └── api.yaml         # OpenAPI 3.0 contract (source of truth)
└── tasks.md             # Phase 2 output (/speckit-tasks command)
```

### Source Code (repository root)

```text
src/main/java/org/ups/sierralabs/
├── domain/
│   ├── model/
│   │   ├── Contact.java           # Pure domain entity (no framework imports)
│   │   └── ContactStatus.java     # Enum: NEW, IN_CONVERSATION, CLOSED
│   └── repository/
│       └── ContactRepository.java # Output port interface (no JPA)
├── application/
│   └── usecase/
│       ├── RegisterContactUseCase.java       # Orchestrates contact creation
│       ├── UpdateContactStatusUseCase.java   # Orchestrates status update
│       └── ListContactsUseCase.java          # Orchestrates paginated list + filter
├── adapters/
│   ├── in/
│   │   └── rest/
│   │       ├── ContactController.java        # Implements generated ContactsApi interface
│   │       └── mapper/
│   │           └── ContactRestMapper.java    # Domain ↔ generated DTO mapping
│   └── out/
│       └── persistence/
│           ├── ContactJpaEntity.java         # JPA-annotated entity (infrastructure detail)
│           ├── ContactJpaRepository.java     # Spring Data JPA interface
│           ├── ContactPersistenceAdapter.java # Implements ContactRepository port
│           └── mapper/
│               └── ContactPersistenceMapper.java # Domain ↔ JPA entity mapping
└── infrastructure/
    └── config/
        └── BeanConfig.java        # Spring wiring (use-case beans, etc.)

src/main/resources/
├── openapi/
│   └── api.yaml                   # Copy of contracts/api.yaml (source for generator)
├── db/
│   ├── schema.sql                 # DDL: CREATE TABLE contacts (runs on startup via Spring)
│   └── data.sql                   # DML: pre-loaded seed contacts for development
└── application.properties         # H2 file-mode datasource, ddl-auto=none (schema.sql owns DDL)

src/test/resources/
└── db/
    └── data-test.sql              # Minimal seed data for integration/functional tests

src/test/java/org/ups/sierralabs/
├── unit/
│   ├── domain/
│   │   └── ContactTest.java                       # Domain invariant tests
│   └── application/
│       ├── RegisterContactUseCaseTest.java
│       ├── UpdateContactStatusUseCaseTest.java
│       └── ListContactsUseCaseTest.java
├── integration/
│   └── adapters/
│       └── out/
│           └── persistence/
│               └── ContactPersistenceAdapterIT.java  # JPA + H2 in-memory
└── functional/
    └── ContactRegistryFT.java                     # Full-stack via MockMvc
```

**Structure Decision**: Single Spring Boot project (no frontend). Clean Architecture layers map
directly to Java packages. Generated OpenAPI sources live in `build/generated-sources/openapi/`.
Schema management uses `schema.sql` (DDL) + `data.sql` (seed) under `src/main/resources/db/`;
`spring.jpa.hibernate.ddl-auto=none` so Spring Boot defers entirely to those scripts.
Test resources carry a separate `data-test.sql` with minimal seed rows for integration and
functional tests; `ddl-auto=create-drop` remains active for the test profile so the schema is
recreated clean each test run.

## Complexity Tracking

> No Constitution Check violations — this section intentionally left empty.
