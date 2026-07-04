package org.ups.sierralabs.adapters.out.persistence;

import jakarta.persistence.*;
import org.ups.sierralabs.domain.model.ContactStatus;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "contacts", indexes = {
    @Index(name = "idx_contacts_email",  columnList = "email"),
    @Index(name = "idx_contacts_phone",  columnList = "phone"),
    @Index(name = "idx_contacts_status", columnList = "status")
})
public class ContactJpaEntity {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(length = 30)
    private String phone;

    @Column(length = 255)
    private String email;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContactStatus status;

    public ContactJpaEntity() {}

    public UUID getId()              { return id; }
    public void setId(UUID id)       { this.id = id; }
    public String getFullName()      { return fullName; }
    public void setFullName(String v){ this.fullName = v; }
    public String getPhone()         { return phone; }
    public void setPhone(String v)   { this.phone = v; }
    public String getEmail()         { return email; }
    public void setEmail(String v)   { this.email = v; }
    public LocalDate getEntryDate()  { return entryDate; }
    public void setEntryDate(LocalDate v){ this.entryDate = v; }
    public ContactStatus getStatus() { return status; }
    public void setStatus(ContactStatus v){ this.status = v; }
}
