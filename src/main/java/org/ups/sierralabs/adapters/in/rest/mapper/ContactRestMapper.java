package org.ups.sierralabs.adapters.in.rest.mapper;

import org.ups.sierralabs.adapters.in.rest.generated.model.ContactResponse;
import org.ups.sierralabs.adapters.in.rest.generated.model.ContactStatus;
import org.ups.sierralabs.domain.model.Contact;

public class ContactRestMapper {

    public ContactResponse toResponse(Contact contact) {
        ContactResponse response = new ContactResponse();
        response.setId(contact.getId());
        response.setFullName(contact.getFullName());
        response.setPhone(contact.getPhone());
        response.setEmail(contact.getEmail());
        response.setEntryDate(contact.getEntryDate());
        response.setStatus(ContactStatus.fromValue(contact.getStatus().name()));
        return response;
    }

    public org.ups.sierralabs.domain.model.ContactStatus toDomainStatus(ContactStatus apiStatus) {
        return org.ups.sierralabs.domain.model.ContactStatus.valueOf(apiStatus.getValue());
    }
}
