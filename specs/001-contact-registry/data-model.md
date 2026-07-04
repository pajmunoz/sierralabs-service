# Data Model: Contact Registry

**Feature**: 001-contact-registry
**Date**: 2026-06-27

---

## Domain Entities

### Contact *(domain layer — no framework dependencies)*

Represents a prospect who has reached out to the consultant.

| Field        | Type            | Constraints                              | Notes                          |
|--------------|-----------------|------------------------------------------|--------------------------------|
| `id`         | UUID            | Not null, immutable, system-generated    | Surrogate key                  |
| `fullName`   | String          | Not null, not blank, max 200 chars       | As provided by the user        |
| `phone`      | String (opt.)   | Nullable, max 30 chars                   | At least one of phone/email    |
| `email`      | String (opt.)   | Nullable, valid email format, max 255    | At least one of phone/email    |
| `entryDate`  | LocalDate       | Not null, immutable, set by system       | Date contact was first saved   |
| `status`     | ContactStatus   | Not null, default NEW                    | Lifecycle state                |

**Business invariants**:
- At least one of `phone` or `email` MUST be present.
- `entryDate` is always set to the server-side date at creation time; it is never user-supplied.
- `id` and `entryDate` are immutable after creation.

---

### ContactStatus *(domain layer — enum)*

Enumeration of valid lifecycle states.

| Value           | Meaning                                              |
|-----------------|------------------------------------------------------|
| `NEW`           | Contact just registered; no follow-up yet            |
| `IN_CONVERSATION` | Active dialogue in progress                        |
| `CLOSED`        | Engagement concluded (won or lost)                   |

**Transition rules**:
- Any status MAY transition to any other status (no enforced directed graph in v1).
- `CLOSED` is a terminal state by convention, not enforced technically.

---

## Persistence Model *(infrastructure layer)*

### `contacts` table

Maps 1:1 to the `Contact` domain entity via a `ContactJpaEntity` class with JPA annotations.
Domain objects are free of JPA annotations.

| Column       | SQL Type         | Constraints              |
|--------------|------------------|--------------------------|
| `id`         | UUID / VARCHAR   | PRIMARY KEY              |
| `full_name`  | VARCHAR(200)     | NOT NULL                 |
| `phone`      | VARCHAR(30)      | NULLABLE                 |
| `email`      | VARCHAR(255)     | NULLABLE                 |
| `entry_date` | DATE             | NOT NULL                 |
| `status`     | VARCHAR(20)      | NOT NULL, default 'NEW'  |

**Index**: `idx_contacts_email` on `email` (supports duplicate check).
**Index**: `idx_contacts_phone` on `phone` (supports duplicate check).
**Index**: `idx_contacts_status` on `status` (supports filtered list queries).

Schema is managed by Spring Boot's `spring.jpa.hibernate.ddl-auto` (create-drop for tests,
validate/update for runtime).

---

## State Transitions

```
      ┌─────────────────────────────────┐
      │                                 │
      ▼           ▼           ▼         │
   [ NEW ] ──► [ IN_CONVERSATION ] ──► [ CLOSED ]
      │                                 ▲
      └─────────────────────────────────┘
```

Any status can be set to any other status via a PUT request. No transition is forbidden in v1.

---

## Validation Rules Summary

| Rule | Layer enforced |
|------|---------------|
| `fullName` not blank | Domain + OpenAPI schema |
| At least one of phone/email present | Domain (use-case validation) |
| `status` must be a valid enum value | OpenAPI schema (enum constraint) |
| Duplicate phone/email → 409 | Application use-case (pre-save check) |
| `entryDate` not user-supplied | Application use-case (ignored if provided) |
