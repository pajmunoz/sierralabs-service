# Research: Contact Registry

**Feature**: 001-contact-registry
**Date**: 2026-06-27

---

## Decision 1: Architectural Layer Structure

**Decision**: Follow Robert C. Martin's Clean Architecture with four explicit layers:
`domain/` → `application/` → `adapters/` → `infrastructure/`.

**Rationale**: Mandated by Constitution Principle I (NON-NEGOTIABLE). Inner layers (domain, application)
have zero framework dependencies; outer layers (adapters, infrastructure) depend inward only.

**Alternatives considered**: Layered MVC (controller → service → repository) — rejected because it
couples business logic to framework annotations and makes domain objects Spring-aware.

---

## Decision 2: API Contract Tool

**Decision**: Use `openapi-generator` Gradle plugin with generator `spring` to produce server-side
interfaces from `src/main/resources/openapi/api.yaml`. The generated `*Api` interfaces are
implemented in the `adapters/in/rest/` layer. Generated code is placed in
`build/generated-sources/openapi/` and MUST NOT be hand-edited.

**Rationale**: Constitution Principle IV (API First) mandates OpenAPI contract before code. The
`openapi-generator` Gradle plugin integrates cleanly with the existing Gradle build.

**Alternatives considered**: springdoc-openapi (generates spec from code annotations) — rejected
because it inverts the API First principle; the spec becomes a side effect of code, not its driver.

---

## Decision 3: Testing Framework and BDD Style

**Decision**: JUnit 5 with AssertJ for fluent assertions. BDD scenario names expressed as
`@DisplayName("Given … When … Then …")`. Three test source sets:
- `src/test/java/.../unit/` — pure unit tests, Mockito for collaborators
- `src/test/java/.../integration/` — `@SpringBootTest` with H2 in-memory DB
- `src/test/java/.../functional/` — full stack via `MockMvc` or `TestRestTemplate`

**Rationale**: Constitution Principle II (BDD Testing, NON-NEGOTIABLE). JUnit 5 + `@DisplayName`
is the idiomatic BDD approach in Spring Boot without requiring Cucumber overhead for an internal
API service.

**Alternatives considered**: Cucumber + Gherkin — provides .feature files but adds tooling overhead
not justified for a single-team service with no external stakeholders consuming the scenarios.

---

## Decision 4: Coverage Enforcement

**Decision**: Use `jacoco` Gradle plugin with two tasks: `jacocoTestReport` (HTML/XML at
`build/reports/jacoco/test/`) and `jacocoTestCoverageVerification` (fails build when per-class
line coverage ≤ 80% or overall line coverage < 80%). Generated sources are excluded from coverage.

**Rationale**: Constitution Principle V mandates these exact thresholds enforced as build failures.

**Alternatives considered**: Manual coverage review — rejected; not enforceable in CI without a
build gate.

---

## Decision 5: Persistence

**Decision**: Spring Data JPA with H2 (file-mode for persistence across restarts, in-memory for
tests). `ContactJpaEntity` lives in `infrastructure/persistence/`; it is mapped to/from the domain
`Contact` via a mapper in `adapters/out/persistence/`. The domain model has no JPA annotations.

**Rationale**: Keeps domain clean (Principle I). H2 is already in `build.gradle`; no additional
dependency needed for v1.

**Alternatives considered**: SQLite via JDBC — provides similar persistence but requires more
boilerplate. H2 file-mode is sufficient for the single-user v1 scope.

---

## Decision 6: Duplicate Detection

**Decision**: Before persisting a new contact, query for existing contacts sharing the same phone
or email. If found, return HTTP 409 Conflict with a descriptive body (the user must explicitly
handle the conflict client-side).

**Rationale**: FR-003 requires a warning; HTTP 409 is the semantically correct status for a
business-rule conflict. The response body identifies which field is duplicated.

**Alternatives considered**: Return 200 with a warning flag — ambiguous; 409 makes the conflict
explicit and forces the client to make a deliberate decision.

---

## Decision 7: Pagination

**Decision**: Spring Data `Pageable` with default page size 20, passed as query parameters
`page` (0-indexed) and `size`. Response body wraps contacts in a standard `Page<ContactResponse>`
envelope including `totalElements`, `totalPages`, `number`.

**Rationale**: FR-006 specifies 20 records/page default. Spring Data Pageable integrates natively
with the generated OpenAPI stubs.

**Alternatives considered**: Cursor-based pagination — more efficient at scale but over-engineered
for the single-user v1 with hundreds of contacts.
