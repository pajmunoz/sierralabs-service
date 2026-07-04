package org.ups.sierralabs.unit.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.ups.sierralabs.application.usecase.ListContactsUseCase;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;
import org.ups.sierralabs.domain.repository.ContactRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class ListContactsUseCaseTest {

    private ContactRepository repository;
    private ListContactsUseCase useCase;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ContactRepository.class);
        useCase = new ListContactsUseCase(repository);
        pageable = PageRequest.of(0, 20);
    }

    @Test
    @DisplayName("Given 3 contacts When listContacts(no filter page 0 size 20) Then returns all 3")
    void list_noFilter_returnsAllContacts() {
        List<Contact> contacts = List.of(
            Contact.create("A", "+57 300 000 0001", null),
            Contact.create("B", "+57 300 000 0002", null),
            Contact.create("C", "+57 300 000 0003", null)
        );
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(contacts));

        Page<Contact> result = useCase.execute(null, pageable);

        assertThat(result.getTotalElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("Given 2 NEW 1 CLOSED When listContacts(filter=NEW) Then returns 2")
    void list_filterByNew_returnsOnlyNew() {
        List<Contact> newContacts = List.of(
            Contact.create("A", "+57 300 000 0001", null),
            Contact.create("B", "+57 300 000 0002", null)
        );
        when(repository.findAllByStatus(eq(ContactStatus.NEW), any(Pageable.class)))
            .thenReturn(new PageImpl<>(newContacts));

        Page<Contact> result = useCase.execute(ContactStatus.NEW, pageable);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).allMatch(c -> c.getStatus() == ContactStatus.NEW);
    }

    @Test
    @DisplayName("Given 0 contacts When listContacts Then returns empty page")
    void list_noContacts_returnsEmptyPage() {
        when(repository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        Page<Contact> result = useCase.execute(null, pageable);

        assertThat(result.isEmpty()).isTrue();
    }
}
