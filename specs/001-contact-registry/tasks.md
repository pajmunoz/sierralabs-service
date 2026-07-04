---
description: "Task list for Contact Registry feature implementation"
---

# Tasks: Contact Registry

**Input**: Design documents from `specs/001-contact-registry/`

**Prerequisites**: plan.md ✅ | spec.md ✅ | research.md ✅ | data-model.md ✅ | contracts/ ✅

**Tests**: Included — BDD testing is NON-NEGOTIABLE per Constitution Principle II.
Tests MUST be written and failing (red) BEFORE any implementation task in each story.

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: User story label (US1, US2, US3)
- All file paths are relative to repository root

---

## Phase 1: Setup

**Purpose**: Project initialization, build tooling, code generation wiring, and DB scripts

- [ ] T001 Copy `specs/001-contact-registry/contracts/api.yaml` to `src/main/resources/openapi/api.yaml`
- [ ] T002 Add `openapi-generator` Gradle plugin to `build.gradle` with generator `spring`, input spec `src/main/resources/openapi/api.yaml`, output `build/generated-sources/openapi`, interface-only mode enabled, base package `org.ups.sierralabs.adapters.in.rest.generated`
- [ ] T003 Add `jacoco` Gradle plugin to `build.gradle` with tasks `jacocoTestReport` and `jacocoTestCoverageVerification`; configure line coverage rules: per-class minimum > 0.80, global minimum ≥ 0.80; exclude `build/generated-sources/**`
- [ ] T004 [P] Create `src/main/resources/db/schema.sql` — DDL for the `contacts` table matching data-model.md: columns `id UUID PRIMARY KEY`, `full_name VARCHAR(200) NOT NULL`, `phone VARCHAR(30)`, `email VARCHAR(255)`, `entry_date DATE NOT NULL`, `status VARCHAR(20) NOT NULL DEFAULT 'NEW'`; include indexes `idx_contacts_email`, `idx_contacts_phone`, `idx_contacts_status`
- [ ] T005 [P] Create `src/main/resources/db/data.sql` — DML with 5 pre-loaded seed contacts in various statuses (NEW, IN_CONVERSATION, CLOSED) covering realistic consultant/SME prospect names; entry dates spread over the last 30 days
- [ ] T006 [P] Create `src/test/resources/db/data-test.sql` — minimal seed data with 3 contacts (one per status: NEW, IN_CONVERSATION, CLOSED) for deterministic integration and functional test scenarios
- [ ] T007 [P] Configure `src/main/resources/application.properties`: H2 file-mode URL `jdbc:h2:file:./data/contactdb`, `spring.jpa.hibernate.ddl-auto=none`, `spring.sql.init.schema-locations=classpath:db/schema.sql`, `spring.sql.init.data-locations=classpath:db/data.sql`, `spring.sql.init.mode=always`
- [ ] T008 [P] Configure `src/test/resources/application-test.properties`: H2 in-memory URL `jdbc:h2:mem:testdb`, `spring.jpa.hibernate.ddl-auto=none`, `spring.sql.init.schema-locations=classpath:db/schema.sql`, `spring.sql.init.data-locations=classpath:db/data-test.sql`, `spring.sql.init.mode=always` — using the same `schema.sql` as production so test and production DDL cannot diverge
- [ ] T009 [P] Create root package structure: `src/main/java/org/ups/sierralabs/{domain,application,adapters,infrastructure}/` (package-info.java files)
- [ ] T010 Run `./gradlew generateOpenApiSources` and verify `ContactsApi` interface and model DTOs generated in `build/generated-sources/openapi/`

---

## Phase 2: Foundational

**Purpose**: Shared domain model and output port — required by all three user stories

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [ ] T011 [P] Create `src/main/java/org/ups/sierralabs/domain/model/ContactStatus.java` — enum with values NEW, IN_CONVERSATION, CLOSED; no framework imports
- [ ] T012 [P] Create `src/main/java/org/ups/sierralabs/domain/model/Contact.java` — pure domain entity with fields: id (UUID), fullName (String), phone (String nullable), email (String nullable), entryDate (LocalDate), status (ContactStatus); no JPA or Spring annotations; include static factory method `Contact.create(fullName, phone, email)` that generates id via `UUID.randomUUID()` and sets entryDate to `LocalDate.now()`
- [ ] T013 Create `src/main/java/org/ups/sierralabs/domain/repository/ContactRepository.java` — output port interface with methods: `save(Contact)`, `findById(UUID)`, `findByPhone(String)`, `findByEmail(String)`, `findAll(Pageable pageable)` (unfiltered), `findAllByStatus(ContactStatus status, Pageable pageable)` (filtered); two distinct methods to avoid null-parameter ambiguity
- [ ] T014 [P] Create `src/main/java/org/ups/sierralabs/adapters/out/persistence/ContactJpaEntity.java` — JPA entity `@Entity @Table(name="contacts")`; fields match schema.sql columns exactly; no domain logic; `@Enumerated(EnumType.STRING)` on status
- [ ] T015 Create `src/main/java/org/ups/sierralabs/adapters/out/persistence/ContactJpaRepository.java` — Spring Data JPA interface extending `JpaRepository<ContactJpaEntity, UUID>` with methods `findByPhone(String)`, `findByEmail(String)`, `findByStatus(ContactStatus, Pageable)`; the unfiltered case uses the inherited `findAll(Pageable)` from `JpaRepository`
- [ ] T016 Create `src/main/java/org/ups/sierralabs/adapters/out/persistence/mapper/ContactPersistenceMapper.java` — maps between `Contact` (domain) and `ContactJpaEntity` (JPA); no Spring annotations in mapping methods
- [ ] T017 Create `src/main/java/org/ups/sierralabs/adapters/out/persistence/ContactPersistenceAdapter.java` — `@Component` implementing `ContactRepository` port via `ContactJpaRepository` and `ContactPersistenceMapper`
- [ ] T018 [P] Create `src/main/java/org/ups/sierralabs/adapters/in/rest/mapper/ContactRestMapper.java` — maps between `Contact` (domain) and generated DTOs (`ContactResponse`, `RegisterContactRequest`, `UpdateContactStatusRequest`)
- [ ] T019 Create `src/main/java/org/ups/sierralabs/infrastructure/config/BeanConfig.java` — `@Configuration` class wiring use-case beans with their `ContactRepository` dependency

**Checkpoint**: Domain model, persistence adapter, and REST mapper complete — user story implementation can begin

---

## Phase 3: User Story 1 — Register a New Contact (Priority: P1) 🎯 MVP

**Goal**: A user can register a contact with name and phone/email, and see it in the list with today's entry date.

**Independent Test**: `POST /api/v1/contacts` with valid payload → HTTP 201 with auto-set `entryDate`; confirm record visible in subsequent `GET /api/v1/contacts`.

### Tests for User Story 1 ⚠️ WRITE FIRST — MUST FAIL BEFORE IMPLEMENTATION

> **Red phase: write tests, run `./gradlew test`, confirm failures before writing any use-case or controller code**

- [ ] T043 [P] [US1] Create `src/test/java/org/ups/sierralabs/unit/domain/ContactTest.java` — domain invariant unit tests (no mocks, no framework); `@DisplayName` BDD scenarios: `Given valid fullName and phone When Contact.create() Then id and entryDate auto-set and status is NEW`; `Given blank fullName When Contact.create() Then throws IllegalArgumentException`; `Given null phone and null email When Contact.create() Then throws IllegalArgumentException`; `Given valid phone and null email When Contact.create() Then contact created successfully`
- [ ] T020 [P] [US1] Create `src/test/java/org/ups/sierralabs/unit/application/RegisterContactUseCaseTest.java` — unit tests with Mockito mock of `ContactRepository`; `@DisplayName` BDD scenarios: `Given valid name+phone When registerContact Then Contact saved and returned`; `Given blank name When registerContact Then throws IllegalArgumentException`; `Given no phone and no email When registerContact Then throws IllegalArgumentException`; `Given duplicate phone When registerContact Then throws DuplicateContactException`
- [ ] T021 [P] [US1] Create `src/test/java/org/ups/sierralabs/integration/adapters/out/persistence/ContactPersistenceAdapterIT.java` — `@DataJpaTest` with H2 in-memory; `@ActiveProfiles("test")`; scenarios: `Given valid Contact When save Then findById returns same contact`; `Given phone already saved When findByPhone Then returns contact`; verifies seed data from `data-test.sql` is loaded
- [ ] T022 [P] [US1] Create `src/test/java/org/ups/sierralabs/functional/ContactRegistryFT.java` — `@SpringBootTest` + `MockMvc`; `@ActiveProfiles("test")`; scenarios: `Given valid payload When POST /api/v1/contacts Then 201 with correct body`; `Given blank name When POST Then 400`; `Given duplicate phone When POST second time Then 409`

### Implementation for User Story 1

- [ ] T023 [US1] Create `src/main/java/org/ups/sierralabs/application/usecase/exception/DuplicateContactException.java` — runtime exception carrying the duplicate field name (phone or email)
- [ ] T024 [US1] Create `src/main/java/org/ups/sierralabs/application/usecase/RegisterContactUseCase.java` — validates fullName not blank; validates at least one of phone/email present; queries `ContactRepository.findByPhone` and `findByEmail` (throws `DuplicateContactException` on hit); calls `Contact.create(...)` then `ContactRepository.save(...)`; returns saved `Contact`
- [ ] T025 [US1] Create `src/main/java/org/ups/sierralabs/adapters/in/rest/ContactController.java` — `@RestController` implementing generated `ContactsApi`; delegates `registerContact(RegisterContactRequest)` to `RegisterContactUseCase`; maps domain result to `ContactResponse` via `ContactRestMapper`
- [ ] T026 [US1] Create `src/main/java/org/ups/sierralabs/adapters/in/rest/GlobalExceptionHandler.java` — `@RestControllerAdvice` mapping: `DuplicateContactException` → 409 `ErrorResponse`, `IllegalArgumentException` → 400 `ErrorResponse`, `NoSuchElementException` → 404 `ErrorResponse`
- [ ] T027 [US1] Wire `RegisterContactUseCase` bean in `BeanConfig.java` with `ContactPersistenceAdapter` injected

**Checkpoint**: `POST /api/v1/contacts` works end-to-end including seed data visible. Run quickstart steps 4–6.

---

## Phase 4: User Story 2 — Update Contact Status (Priority: P2)

**Goal**: A user can change a contact's status to IN_CONVERSATION or CLOSED and the change persists.

**Independent Test**: Given a contact registered or loaded from seed data, `PUT /api/v1/contacts/{id}/status` → HTTP 200 with updated status; re-fetch confirms persistence.

### Tests for User Story 2 ⚠️ WRITE FIRST — MUST FAIL BEFORE IMPLEMENTATION

- [ ] T028 [P] [US2] Create `src/test/java/org/ups/sierralabs/unit/application/UpdateContactStatusUseCaseTest.java` — unit tests; scenarios: `Given existing contact When updateStatus(IN_CONVERSATION) Then status updated and saved`; `Given unknown id When updateStatus Then throws NoSuchElementException`
- [ ] T029 [US2] Add method to `ContactRegistryFT.java` (depends on T022 — file must exist): `Given registered contact When PUT /api/v1/contacts/{id}/status with IN_CONVERSATION Then 200 and status equals IN_CONVERSATION`; `Given invalid status string When PUT Then 400`; `Given unknown id When PUT Then 404`

### Implementation for User Story 2

- [ ] T030 [US2] Create `src/main/java/org/ups/sierralabs/application/usecase/UpdateContactStatusUseCase.java` — loads contact via `ContactRepository.findById` (throws `NoSuchElementException` if absent); sets new status; calls `ContactRepository.save`; returns updated `Contact`
- [ ] T031 [US2] Add `updateContactStatus(UUID id, UpdateContactStatusRequest)` method to `ContactController.java` delegating to `UpdateContactStatusUseCase`; maps result to `ContactResponse`
- [ ] T032 [US2] Wire `UpdateContactStatusUseCase` bean in `BeanConfig.java`

**Checkpoint**: `PUT /api/v1/contacts/{id}/status` works including against seed-data contacts. Run quickstart steps 7–8.

---

## Phase 5: User Story 3 — View and Filter Contact List (Priority: P3)

**Goal**: A user sees all contacts paginated (newest first), optionally filtered by status. Seed data is visible on first launch.

**Independent Test**: On fresh start, `GET /api/v1/contacts` returns seed contacts; `GET /api/v1/contacts?status=NEW` returns only NEW contacts.

### Tests for User Story 3 ⚠️ WRITE FIRST — MUST FAIL BEFORE IMPLEMENTATION

- [ ] T033 [P] [US3] Create `src/test/java/org/ups/sierralabs/unit/application/ListContactsUseCaseTest.java` — unit tests; scenarios: `Given 3 contacts When listContacts(no filter page 0 size 20) Then returns all 3`; `Given 2 NEW 1 CLOSED When listContacts(filter=NEW) Then returns 2`; `Given 0 contacts When listContacts Then returns empty page`
- [ ] T034 [US3] Add method to `ContactRegistryFT.java` (depends on T022 — file must exist): `Given seed data loaded When GET /api/v1/contacts Then 200 paginated content non-empty ordered by entryDate desc`; `Given status filter NEW When GET /api/v1/contacts?status=NEW Then only NEW contacts`; `Given no contacts match filter When GET Then 200 with empty content array`

### Implementation for User Story 3[/]
- [ ] T035 [US3] Create `src/main/java/org/ups//////////////////////////(|>.9\\\\\\\]=[-sierralabs/application/usecase/ListContactsUseCase.java` — accepts nullable `ContactStatus` filter and `Pageable`; when filter is null delegates to `ContactRepository.findAll(pageable)`; when filter is non-null delegates to `ContactRepository.findAllByStatus(filter, pageable)`; returns `Page<Contact>`
- [ ] T036 [US3] Add `listContacts(ContactStatus status, Integer page, Integer size)` method to `ContactController.java` delegating to `ListContactsUseCase`; builds `PageRequest.of(page, size, Sort.by("entryDate").descending())`; maps `Page<Contact>` to `ContactPage` response
- [ ] T037 [US3] Wire `ListContactsUseCase` bean in `BeanConfig.java`

**Checkpoint**: `GET /api/v1/contacts` returns seed data on first launch and supports status filtering. Run quickstart steps 9–10.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Coverage gate, persistence validation, and final sanity checks

- [ ] T038 Run `./gradlew test jacocoTestReport jacocoTestCoverageVerification` and fix any coverage gap until build passes (per-class line > 80%, global line ≥ 80%); generated sources excluded
- [ ] T039 [P] Validate H2 file-mode persistence: run quickstart step 11 (restart app, verify both seed data and user-created contacts survive restart)
- [ ] T040 [P] Add `src/test/java/org/ups/sierralabs/integration/ApplicationContextIT.java` — `@SpringBootTest` smoke test verifying Spring context loads and seed data is present (`data-test.sql` rows visible via `ContactJpaRepository`)
- [ ] T041 [P] Audit all classes in `src/main/java/org/ups/sierralabs/domain/` and `src/main/java/org/ups/sierralabs/application/` — assert zero imports from `org.springframework`, `jakarta.persistence`, or any framework; fix any violations
- [ ] T042 Run full quickstart validation checklist (`specs/001-contact-registry/quickstart.md`) end-to-end and confirm all items pass

---

## Phase 7: Convergence

- [ ] T044 CRITICAL: Remove Spring Data imports (`Page`, `Pageable`) from `src/main/java/org/ups/sierralabs/domain/repository/ContactRepository.java` and `src/main/java/org/ups/sierralabs/application/usecase/ListContactsUseCase.java`; introduce domain-owned pagination port types (e.g. `ContactPage<T>` record and `ContactPageRequest`) in `domain/model/`; update `ContactPersistenceAdapter` to map Spring Data `Page` → domain page type; update `ContactController` to map domain page request → Spring `PageRequest` per Constitution I (contradicts)
- [X] T045 [P] Add missing US2/AC3 functional test to `src/test/java/org/ups/sierralabs/functional/ContactRegistryFT.java`: `@DisplayName("Given invalid status string When PUT /api/v1/contacts/{id}/status Then 400")` — POST a contact, then PUT with body `{"status":"INVALID_VALUE"}`, expect HTTP 400 per US2/AC3 (missing)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on Phase 1 (T010 must pass) — BLOCKS all user stories
- **US1 (Phase 3)**: Depends on Phase 2 completion
- **US2 (Phase 4)**: Depends on Phase 2 completion; independent from US1
- **US3 (Phase 5)**: Depends on Phase 2 completion; independent from US1 and US2
- **Polish (Phase 6)**: Depends on all desired user stories complete

### User Story Dependencies

- **US1 (P1)**: Can start after Foundational — no dependency on US2 or US3
- **US2 (P2)**: Can start after Foundational — no dependency on US1 or US3
- **US3 (P3)**: Can start after Foundational — no dependency on US1 or US2

### Within Each User Story

- Tests MUST be written and FAIL before implementation (Constitution Principle II — NON-NEGOTIABLE)
- Exception class before use case
- Use case before controller method
- Controller before wiring in BeanConfig

### Parallel Opportunities

- T004, T005, T006, T007, T008, T009 can run in parallel (Phase 1)
- T011, T012, T014, T018 can run in parallel (Phase 2)
- T043, T020, T021, T022 can run in parallel (US1 red phase)
- T028 can run in parallel with T029 only after T022 exists (T029 touches same file as T022)
- T033 can run in parallel; T034 only after T022 exists (T034 touches same file as T022)
- T038, T039, T040, T041 can run in parallel (Polish)

---

## Parallel Example: User Story 1 (Red Phase)

```bash
# Launch all US1 tests together — must all FAIL before any implementation:
Task T043: "ContactTest.java — domain invariant unit tests"
Task T020: "RegisterContactUseCaseTest.java — unit tests"
Task T021: "ContactPersistenceAdapterIT.java — integration (verifies seed data)"
Task T022: "ContactRegistryFT.java — functional full-stack"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001–T010) — includes DB scripts
2. Complete Phase 2: Foundational (T011–T019) — CRITICAL BLOCKER
3. Write US1 tests → confirm RED (T020–T022)
4. Implement US1 (T023–T027) → confirm GREEN
5. **STOP and VALIDATE**: Run quickstart steps 4–6 (seed contacts visible, new contact registers)
6. Run `./gradlew test jacocoTestReport`

### Incremental Delivery

1. Setup + Foundational → Foundation + DB scripts ready
2. US1 → Contact registration + seed data visible → Demo to user
3. US2 → Status updates working → Demo
4. US3 → List + filter with seed data → Demo
5. Polish → Coverage gates pass → Release-ready

---

## Notes

- [P] tasks = different files, no dependencies — safe to parallelize
- [Story] label maps task to user story for traceability
- Tests-first is NON-NEGOTIABLE (Constitution Principle II) — never skip the red phase
- `schema.sql` owns all DDL; `ddl-auto=none` in main profile — do not add JPA schema generation
- `data.sql` seed contacts are always loaded in the main profile; `data-test.sql` only in test profile
- Domain (`domain/`) and application (`application/`) must remain framework-free (T041 validates this)
- Exception package path: `src/main/java/org/ups/sierralabs/application/usecase/exception/` (created by T023; absent from plan tree — add it mentally under `application/usecase/`)
- Generated OpenAPI sources in `build/generated-sources/` are excluded from coverage and MUST NOT be hand-edited

---

## Phase 8: Convergence

- [ ] T046 [US1] Add functional test to `src/test/java/org/ups/sierralabs/functional/ContactRegistryFT.java`: `@DisplayName("Given duplicate email When POST /api/v1/contacts second time Then 409")` — register a contact with email, then POST again with same email, expect HTTP 409; completes FR-003 coverage at the functional layer (phone path already tested by T022) per FR-003 (partial)
- [ ] T047 Remove `src/main/resources/application.yaml` — it contains only `spring.application.name: sierralabs-service` which duplicates `application.properties`; the plan specifies `application.properties` only; having both is unrequested and risks future confusion per plan: storage decision (unrequested)
