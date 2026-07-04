package org.ups.sierralabs.application.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;
import org.ups.sierralabs.domain.repository.ContactRepository;

public class ListContactsUseCase {

    private final ContactRepository contactRepository;

    public ListContactsUseCase(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public Page<Contact> execute(ContactStatus filter, Pageable pageable) {
        if (filter != null) {
            return contactRepository.findAllByStatus(filter, pageable);
        }
        return contactRepository.findAll(pageable);
    }
}
