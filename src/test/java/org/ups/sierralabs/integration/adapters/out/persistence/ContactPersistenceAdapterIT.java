package org.ups.sierralabs.integration.adapters.out.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.ups.sierralabs.adapters.out.persistence.ContactJpaRepository;
import org.ups.sierralabs.adapters.out.persistence.ContactPersistenceAdapter;
import org.ups.sierralabs.adapters.out.persistence.mapper.ContactPersistenceMapper;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({ContactPersistenceAdapter.class, ContactPersistenceMapper.class})
class ContactPersistenceAdapterIT {

    @Autowired
    private ContactPersistenceAdapter adapter;

    @Autowired
    private ContactJpaRepository jpaRepository;

    @Test
    @DisplayName("Given valid Contact When save Then findById returns same contact")
    void save_thenFindById_returnsContact() {
        Contact contact = Contact.create("Carlos Ruiz", "+57 320 999 8877", null);
        Contact saved = adapter.save(contact);

        Optional<Contact> found = adapter.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getFullName()).isEqualTo("Carlos Ruiz");
        assertThat(found.get().getStatus()).isEqualTo(ContactStatus.NEW);
    }

    @Test
    @DisplayName("Given phone already saved When findByPhone Then returns contact")
    void findByPhone_existingPhone_returnsContact() {
        Contact contact = Contact.create("María López", "+57 311 000 1111", null);
        adapter.save(contact);

        Optional<Contact> found = adapter.findByPhone("+57 311 000 1111");

        assertThat(found).isPresent();
        assertThat(found.get().getFullName()).isEqualTo("María López");
    }

    @Test
    @DisplayName("Given test seed data loaded When findAll Then returns at least 3 contacts")
    void findAll_seedDataLoaded_returnsContacts() {
        // data-test.sql seeds 3 contacts
        long count = jpaRepository.count();
        assertThat(count).isGreaterThanOrEqualTo(3);
    }
}
