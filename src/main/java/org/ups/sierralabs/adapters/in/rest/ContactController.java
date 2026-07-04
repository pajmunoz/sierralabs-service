package org.ups.sierralabs.adapters.in.rest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.ups.sierralabs.adapters.in.rest.generated.api.ContactsApi;
import org.ups.sierralabs.adapters.in.rest.generated.model.*;
import org.ups.sierralabs.adapters.in.rest.mapper.ContactRestMapper;
import org.ups.sierralabs.application.usecase.ListContactsUseCase;
import org.ups.sierralabs.application.usecase.RegisterContactUseCase;
import org.ups.sierralabs.application.usecase.UpdateContactStatusUseCase;
import org.ups.sierralabs.domain.model.Contact;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ContactController implements ContactsApi {

    private final RegisterContactUseCase registerContactUseCase;
    private final UpdateContactStatusUseCase updateContactStatusUseCase;
    private final ListContactsUseCase listContactsUseCase;
    private final ContactRestMapper mapper;

    public ContactController(RegisterContactUseCase registerContactUseCase,
                             UpdateContactStatusUseCase updateContactStatusUseCase,
                             ListContactsUseCase listContactsUseCase,
                             ContactRestMapper mapper) {
        this.registerContactUseCase = registerContactUseCase;
        this.updateContactStatusUseCase = updateContactStatusUseCase;
        this.listContactsUseCase = listContactsUseCase;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<ContactResponse> registerContact(RegisterContactRequest request) {
        Contact contact = registerContactUseCase.execute(
            request.getFullName(),
            request.getPhone(),
            request.getEmail()
        );
        return ResponseEntity.status(201).body(mapper.toResponse(contact));
    }

    @Override
    public ResponseEntity<ContactResponse> updateContactStatus(UUID id,
                                                               UpdateContactStatusRequest request) {
        org.ups.sierralabs.domain.model.ContactStatus domainStatus =
            mapper.toDomainStatus(request.getStatus());
        Contact updated = updateContactStatusUseCase.execute(id, domainStatus);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @Override
    public ResponseEntity<ContactPage> listContacts(ContactStatus status,
                                                    Integer page,
                                                    Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        org.ups.sierralabs.domain.model.ContactStatus domainStatus =
            status != null ? mapper.toDomainStatus(status) : null;

        Page<Contact> result = listContactsUseCase.execute(
            domainStatus,
            PageRequest.of(pageNum, pageSize, Sort.by("entryDate").descending())
        );

        ContactPage contactPage = new ContactPage();
        contactPage.setContent(result.getContent().stream().map(mapper::toResponse).toList());
        contactPage.setTotalElements(result.getTotalElements());
        contactPage.setTotalPages(result.getTotalPages());
        contactPage.setNumber(result.getNumber());
        contactPage.setSize(result.getSize());
        return ResponseEntity.ok(contactPage);
    }
}
