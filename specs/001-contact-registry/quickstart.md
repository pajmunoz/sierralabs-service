# Quickstart Validation Guide: Contact Registry

**Feature**: 001-contact-registry
**Date**: 2026-06-27

This guide describes how to validate that the Contact Registry feature works end-to-end once
implemented. It does not contain implementation code — see `tasks.md` for that.

---

## Prerequisites

- Java 25 installed and on `PATH`
- Gradle wrapper available (`./gradlew`)
- No other process occupying port `8080`

---

## Step 1 — Build and verify code generation

```bash
./gradlew generateOpenApiSources
```

**Expected**: `build/generated-sources/openapi/` contains the generated `ContactsApi` interface
and model classes. Build should succeed with zero errors.

---

## Step 2 — Run the full test suite with coverage gate

```bash
./gradlew test jacocoTestReport jacocoTestCoverageVerification
```

**Expected**:
- All unit, integration, and functional tests pass (green).
- Coverage report generated at `build/reports/jacoco/test/html/index.html`.
- Build does NOT fail on coverage thresholds (per-class line > 80%, global line ≥ 80%).

---

## Step 3 — Start the application

```bash
./gradlew bootRun
```

**Expected**: Application starts on `http://localhost:8080`. Log line shows
`Tomcat started on port 8080`.

---

## Step 4 — Register a contact (US1 — P1)

```bash
curl -s -X POST http://localhost:8080/api/v1/contacts \
  -H "Content-Type: application/json" \
  -d '{"fullName":"María García","phone":"+57 310 123 4567","email":"maria@ejemplo.com"}' \
  | jq .
```

**Expected response** (HTTP 201):
```json
{
  "id": "<uuid>",
  "fullName": "María García",
  "phone": "+57 310 123 4567",
  "email": "maria@ejemplo.com",
  "entryDate": "<today-date>",
  "status": "NEW"
}
```

Save the `id` value for the next steps.

---

## Step 5 — Validate duplicate detection (US1 scenario 3)

```bash
curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8080/api/v1/contacts \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Otro","phone":"+57 310 123 4567"}'
```

**Expected**: HTTP `409`.

---

## Step 6 — Validate missing name rejection (US1 scenario 2)

```bash
curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8080/api/v1/contacts \
  -H "Content-Type: application/json" \
  -d '{"fullName":"  ","phone":"+57 300 000 0000"}'
```

**Expected**: HTTP `400`.

---

## Step 7 — Update contact status (US2 — P2)

Replace `<id>` with the UUID from Step 4.

```bash
curl -s -X PUT http://localhost:8080/api/v1/contacts/<id>/status \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_CONVERSATION"}' \
  | jq .status
```

**Expected**: `"IN_CONVERSATION"`

---

## Step 8 — Validate invalid status rejection (US2 scenario 3)

```bash
curl -s -o /dev/null -w "%{http_code}" -X PUT http://localhost:8080/api/v1/contacts/<id>/status \
  -H "Content-Type: application/json" \
  -d '{"status":"INVALID_VALUE"}'
```

**Expected**: HTTP `400`.

---

## Step 9 — List all contacts (US3 — P3)

```bash
curl -s "http://localhost:8080/api/v1/contacts" | jq '.totalElements, .content[0].fullName'
```

**Expected**: `totalElements` ≥ 1 and `"María García"` visible.

---

## Step 10 — Filter by status (US3 scenario 2)

```bash
curl -s "http://localhost:8080/api/v1/contacts?status=IN_CONVERSATION" | jq '.content | length'
```

**Expected**: `1` (the contact updated in Step 7).

---

## Step 11 — Persistence across restarts

Stop the application (`Ctrl+C`), restart with `./gradlew bootRun`, then repeat Step 9.

**Expected**: The contact registered in Step 4 is still present (H2 file-mode persists data).

---

## Validation Checklist

- [ ] Code generation produces `ContactsApi` interface without errors
- [ ] All tests pass with coverage gates met
- [ ] POST `/contacts` returns 201 with correct body and auto-set `entryDate`
- [ ] Duplicate phone/email returns 409
- [ ] Blank name returns 400
- [ ] PUT `/contacts/{id}/status` updates and returns new status
- [ ] Invalid status value returns 400
- [ ] GET `/contacts` returns paginated list in entry-date-descending order
- [ ] Status filter returns only matching contacts
- [ ] Data survives application restart

---

## Reference

- OpenAPI contract: `specs/001-contact-registry/contracts/api.yaml`
- Data model: `specs/001-contact-registry/data-model.md`
- Constitution: `.specify/memory/constitution.md`
