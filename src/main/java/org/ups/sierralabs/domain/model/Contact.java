package org.ups.sierralabs.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public class Contact {

    private final UUID id;
    private final String fullName;
    private final String phone;
    private final String email;
    private final LocalDate entryDate;
    private ContactStatus status;

    private Contact(UUID id, String fullName, String phone, String email,
                    LocalDate entryDate, ContactStatus status) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.entryDate = entryDate;
        this.status = status;
    }

    public static Contact create(String fullName, String phone, String email) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("fullName must not be blank");
        }
        if ((phone == null || phone.isBlank()) && (email == null || email.isBlank())) {
            throw new IllegalArgumentException("At least one of phone or email must be provided");
        }
        return new Contact(UUID.randomUUID(), fullName.trim(),
                nullIfBlank(phone), nullIfBlank(email),
                LocalDate.now(), ContactStatus.NEW);
    }

    public static Contact reconstitute(UUID id, String fullName, String phone, String email,
                                       LocalDate entryDate, ContactStatus status) {
        return new Contact(id, fullName, phone, email, entryDate, status);
    }

    public Contact withStatus(ContactStatus newStatus) {
        return new Contact(id, fullName, phone, email, entryDate, newStatus);
    }

    public UUID getId()            { return id; }
    public String getFullName()    { return fullName; }
    public String getPhone()       { return phone; }
    public String getEmail()       { return email; }
    public LocalDate getEntryDate(){ return entryDate; }
    public ContactStatus getStatus(){ return status; }

    private static String nullIfBlank(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
