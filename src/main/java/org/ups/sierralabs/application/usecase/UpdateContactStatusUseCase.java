package org.ups.sierralabs.application.usecase;

import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;
import org.ups.sierralabs.domain.repository.ContactRepository;

import java.util.NoSuchElementException;
import java.util.UUID;

public class UpdateContactStatusUseCase {

    private final ContactRepository contactRepository;

    public UpdateContactStatusUseCase(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public Contact execute(UUID id, ContactStatus newStatus) {
        Contact contact = contactRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Contact not found: " + id));
        Contact updated = contact.withStatus(newStatus);
        return contactRepository.save(updated);
    }
}
