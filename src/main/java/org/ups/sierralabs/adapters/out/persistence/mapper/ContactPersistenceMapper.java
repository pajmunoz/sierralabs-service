package org.ups.sierralabs.adapters.out.persistence.mapper;

import org.ups.sierralabs.adapters.out.persistence.ContactJpaEntity;
import org.ups.sierralabs.domain.model.Contact;

public class ContactPersistenceMapper {

    public ContactJpaEntity toEntity(Contact contact) {
        ContactJpaEntity entity = new ContactJpaEntity();
        entity.setId(contact.getId());
        entity.setFullName(contact.getFullName());
        entity.setPhone(contact.getPhone());
        entity.setEmail(contact.getEmail());
        entity.setEntryDate(contact.getEntryDate());
        entity.setStatus(contact.getStatus());
        return entity;
    }

    public Contact toDomain(ContactJpaEntity entity) {
        return Contact.reconstitute(
            entity.getId(),
            entity.getFullName(),
            entity.getPhone(),
            entity.getEmail(),
            entity.getEntryDate(),
            entity.getStatus()
        );
    }
}
