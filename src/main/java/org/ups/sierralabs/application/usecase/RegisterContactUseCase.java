package org.ups.sierralabs.application.usecase;

import org.ups.sierralabs.application.usecase.exception.DuplicateContactException;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.repository.ContactRepository;

public class RegisterContactUseCase {

    private final ContactRepository contactRepository;

    public RegisterContactUseCase(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public Contact execute(String fullName, String phone, String email) {
        if (phone != null && !phone.isBlank()) {
            contactRepository.findByPhone(phone.trim()).ifPresent(c -> {
                throw new DuplicateContactException("phone");
            });
        }
        if (email != null && !email.isBlank()) {
            contactRepository.findByEmail(email.trim()).ifPresent(c -> {
                throw new DuplicateContactException("email");
            });
        }
        Contact contact = Contact.create(fullName, phone, email);
        return contactRepository.save(contact);
    }
}
