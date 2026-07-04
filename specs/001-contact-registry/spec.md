# Feature Specification: Contact Registry

**Feature Branch**: `001-contact-registry`

**Created**: 2026-06-27

**Status**: Draft

**Input**: User description: "Como consultora independiente o propietario de pyme, quiero registrar
en un solo lugar los contactos que me escriben, para dejar de depender de conversaciones sueltas de
WhatsApp y no perder prospectos."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Register a New Contact (Priority: P1)

As an independent consultant or SME owner, I receive messages from potential clients through
WhatsApp or other channels. I want to register that contact in a centralized system so I have a
permanent record with their name, contact information, and the date they first reached out.

**Why this priority**: Without this story there is no registry at all. It is the minimum viable
capability that prevents losing prospects.

**Independent Test**: A user can open the system, fill in a contact's name and contact detail, save
it, and immediately see it listed with the current date — no other feature is needed to verify this.

**Acceptance Scenarios**:

1. **Given** the system is running and accessible, **When** I submit a new contact with a name and
   at least one contact channel (e.g., phone number or email), **Then** the contact is saved and
   appears in my contact list with the entry date automatically set to today.
2. **Given** I try to save a contact without a name, **When** I submit the form, **Then** the
   system rejects the submission and informs me that the name is required.
3. **Given** I try to save a contact with a duplicate phone number that already exists, **When** I
   submit the form, **Then** the system rejects the submission and informs me that a contact with
   that phone number already exists (no record is created; I must change the phone number or use a
   different contact entry).

---

### User Story 2 - Update Contact Status (Priority: P2)

As an independent consultant or SME owner, I want to update the status of a registered contact
(New, In Conversation, Closed) so I can track where each prospect stands in my sales process.

**Why this priority**: Tracking status is the core value proposition after registration — without it
the registry is a static list with no actionable insight.

**Independent Test**: Given at least one registered contact (from US1), a user can select it, change
its status, save, and the updated status is immediately visible in the contact list.

**Acceptance Scenarios**:

1. **Given** a contact with status "New", **When** I change its status to "In Conversation" and
   save, **Then** the contact's status reflects "In Conversation" and the change is persisted.
2. **Given** a contact with any status, **When** I change its status to "Closed" and save, **Then**
   the contact is marked as "Closed" and remains visible in the list (not deleted).
3. **Given** I try to set an invalid status value, **When** I submit the change, **Then** the system
   rejects it and informs me that only "New", "In Conversation", and "Closed" are valid options.

---

### User Story 3 - View and Filter Contact List (Priority: P3)

As an independent consultant or SME owner, I want to see all my registered contacts in a single
list, optionally filtered by status, so I can quickly identify which prospects need follow-up.

**Why this priority**: Visibility over the full list makes the registry useful as a daily tool, but
delivering P1 and P2 first gives immediate value.

**Independent Test**: Given multiple contacts with different statuses, a user can open the contact
list, apply a status filter, and see only the matching contacts.

**Acceptance Scenarios**:

1. **Given** I have multiple contacts with different statuses, **When** I open the contact list
   without any filter, **Then** all contacts are displayed ordered by entry date descending.
2. **Given** I apply a "New" filter, **When** the list refreshes, **Then** only contacts with status
   "New" are shown.
3. **Given** no contacts exist, **When** I open the contact list, **Then** the system shows an empty
   state message instead of an error.

---

### Edge Cases

- What happens when a contact is saved with only whitespace as a name? → The system MUST treat it
  as an empty name and reject the submission.
- What happens if the same contact is registered twice by accident? → The system warns on duplicate
  phone/email (US1 scenario 3) but does not auto-merge; the user decides.
- What happens if the status list is extended in the future? → Out of scope for v1. The three
  statuses (New, In Conversation, Closed) are fixed; adding new values requires a code change.
- How are contacts displayed when there are hundreds of them? → Pagination is applied (default 20
  per page); no infinite scroll in v1.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow a user to create a contact record containing at minimum: full name,
  at least one contact channel (phone or email), and automatically recorded entry date.
- **FR-002**: System MUST reject contact creation when the name field is empty or contains only
  whitespace.
- **FR-003**: System MUST warn the user when a new contact shares a phone number or email with an
  existing contact, before persisting the record.
- **FR-004**: System MUST allow updating a contact's status to one of three values: New, In
  Conversation, Closed.
- **FR-005**: System MUST reject status updates that use values outside the defined set (New, In
  Conversation, Closed).
- **FR-006**: System MUST display all registered contacts in a list, ordered by entry date
  descending, with pagination (20 records per page by default).
- **FR-007**: System MUST allow filtering the contact list by status.
- **FR-008**: System MUST show an empty-state message when no contacts match the current filter or
  when no contacts exist.
- **FR-009**: System MUST persist all contact data (creation, status updates) durably so that
  records survive application restarts.

### Key Entities

- **Contact**: Represents a prospect who has reached out. Key attributes: full name, contact
  channel(s) (phone, email), entry date (system-set), status (New / In Conversation / Closed).
- **ContactStatus**: Enumeration of allowed lifecycle states for a Contact. API enum values: NEW,
  IN_CONVERSATION, CLOSED (correspond to display labels "New", "In Conversation", "Closed"
  respectively).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can register a new contact in under 60 seconds from opening the form to seeing
  the contact appear in the list.
- **SC-002**: 100% of contacts registered through the system retain their data and status after an
  application restart.
- **SC-003**: A user can find any specific contact in their list within 30 seconds using status
  filters.
- **SC-004**: Zero prospects are lost due to the system — every submitted contact is either
  persisted or the user receives an explicit error explaining why it was not saved.
- **SC-005**: Users report that the contact list gives them a complete picture of their pipeline
  without needing to consult WhatsApp history.

## Assumptions

- The system is a single-user application (one consultant/owner per instance); multi-tenancy and
  shared team access are out of scope for v1.
- "Contact channel" covers phone number and/or email. Social media handles are out of scope for v1.
- Entry date is always the server-side date when the contact is first saved; users cannot backdate.
- Contacts are never hard-deleted; "Closed" status is the end state (soft lifecycle management).
- No authentication/login system is required for v1 — the application is accessed locally or on a
  private network.
- Pagination page size of 20 is the default; it may be configurable in later versions but is fixed
  for v1.
- The application is a REST API backend (Spring Boot); a frontend UI is out of scope for this
  feature — integration is via API clients.
