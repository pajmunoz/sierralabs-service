package org.ups.sierralabs.adapters.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.ups.sierralabs.adapters.out.persistence.mapper.ContactPersistenceMapper;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.model.ContactStatus;
import org.ups.sierralabs.domain.repository.ContactRepository;

import java.util.Optional;
import java.util.UUID;

@Component
public class ContactPersistenceAdapter implements ContactRepository {

    private final ContactJpaRepository jpaRepository;
    private final ContactPersistenceMapper mapper;

    public ContactPersistenceAdapter(ContactJpaRepository jpaRepository,
                                     ContactPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Contact save(Contact contact) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(contact)));
    }

    @Override
    public Optional<Contact> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Contact> findByPhone(String phone) {
        return jpaRepository.findByPhone(phone).map(mapper::toDomain);
    }

    @Override
    public Optional<Contact> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Page<Contact> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Contact> findAllByStatus(ContactStatus status, Pageable pageable) {
        return jpaRepository.findByStatus(status, pageable).map(mapper::toDomain);
    }
}
