package org.ups.sierralabs.unit.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.ups.sierralabs.application.usecase.UpdateContactStatusUseCase;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;
import org.ups.sierralabs.domain.repository.ContactRepository;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class UpdateContactStatusUseCaseTest {

    private ContactRepository repository;
    private UpdateContactStatusUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ContactRepository.class);
        useCase = new UpdateContactStatusUseCase(repository);
    }

    @Test
    @DisplayName("Given existing contact When updateStatus(IN_CONVERSATION) Then status updated and saved")
    void update_existingContact_updatesStatus() {
        Contact contact = Contact.create("Test User", "+57 300 000 0001", null);
        when(repository.findById(contact.getId())).thenReturn(Optional.of(contact));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Contact result = useCase.execute(contact.getId(), ContactStatus.IN_CONVERSATION);

        assertThat(result.getStatus()).isEqualTo(ContactStatus.IN_CONVERSATION);
    }

    @Test
    @DisplayName("Given unknown id When updateStatus Then throws NoSuchElementException")
    void update_unknownId_throwsNoSuchElementException() {
        UUID unknownId = UUID.randomUUID();
        when(repository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(unknownId, ContactStatus.CLOSED))
            .isInstanceOf(NoSuchElementException.class);
    }
}
