package org.ups.sierralabs.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;

import java.util.Optional;
import java.util.UUID;

public interface ContactRepository {

    Contact save(Contact contact);

    Optional<Contact> findById(UUID id);

    Optional<Contact> findByPhone(String phone);

    Optional<Contact> findByEmail(String email);

    Page<Contact> findAll(Pageable pageable);

    Page<Contact> findAllByStatus(ContactStatus status, Pageable pageable);
}
