package org.ups.sierralabs.unit.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContactTest {

    @Test
    @DisplayName("Given valid fullName and phone When Contact.create() Then id and entryDate auto-set and status is NEW")
    void create_withValidNameAndPhone_setsIdEntryDateAndStatusNew() {
        Contact contact = Contact.create("María García", "+57 310 111 2233", null);

        assertThat(contact.getId()).isNotNull();
        assertThat(contact.getEntryDate()).isEqualTo(LocalDate.now());
        assertThat(contact.getStatus()).isEqualTo(ContactStatus.NEW);
        assertThat(contact.getFullName()).isEqualTo("María García");
        assertThat(contact.getPhone()).isEqualTo("+57 310 111 2233");
    }

    @Test
    @DisplayName("Given blank fullName When Contact.create() Then throws IllegalArgumentException")
    void create_withBlankName_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> Contact.create("   ", "+57 300 000 0000", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("fullName");
    }

    @Test
    @DisplayName("Given null phone and null email When Contact.create() Then throws IllegalArgumentException")
    void create_withNoPhoneAndNoEmail_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> Contact.create("Pedro Pérez", null, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("phone or email");
    }

    @Test
    @DisplayName("Given valid phone and null email When Contact.create() Then contact created successfully")
    void create_withPhoneAndNoEmail_createsContact() {
        Contact contact = Contact.create("Ana Torres", "+57 300 111 2222", null);

        assertThat(contact.getPhone()).isEqualTo("+57 300 111 2222");
        assertThat(contact.getEmail()).isNull();
    }

    @Test
    @DisplayName("Given null phone and valid email When Contact.create() Then contact created successfully")
    void create_withEmailAndNoPhone_createsContact() {
        Contact contact = Contact.create("Luis Ramos", null, "luis@ejemplo.com");

        assertThat(contact.getEmail()).isEqualTo("luis@ejemplo.com");
        assertThat(contact.getPhone()).isNull();
    }

    @Test
    @DisplayName("Given contact When withStatus(CLOSED) Then new contact has CLOSED status")
    void withStatus_returnsNewContactWithUpdatedStatus() {
        Contact contact = Contact.create("Test", "+57 300 000 0001", null);
        Contact updated = contact.withStatus(ContactStatus.CLOSED);

        assertThat(updated.getStatus()).isEqualTo(ContactStatus.CLOSED);
        assertThat(updated.getId()).isEqualTo(contact.getId());
    }
}
