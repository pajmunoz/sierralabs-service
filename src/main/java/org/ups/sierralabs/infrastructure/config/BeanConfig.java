package org.ups.sierralabs.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.sierralabs.adapters.in.rest.mapper.ContactRestMapper;
import org.ups.sierralabs.adapters.out.persistence.mapper.ContactPersistenceMapper;
import org.ups.sierralabs.application.usecase.ListContactsUseCase;
import org.ups.sierralabs.application.usecase.RegisterContactUseCase;
import org.ups.sierralabs.application.usecase.UpdateContactStatusUseCase;
import org.ups.sierralabs.domain.repository.ContactRepository;

@Configuration
public class BeanConfig {

    @Bean
    public ContactPersistenceMapper contactPersistenceMapper() {
        return new ContactPersistenceMapper();
    }

    @Bean
    public ContactRestMapper contactRestMapper() {
        return new ContactRestMapper();
    }

    @Bean
    public RegisterContactUseCase registerContactUseCase(ContactRepository contactRepository) {
        return new RegisterContactUseCase(contactRepository);
    }

    @Bean
    public UpdateContactStatusUseCase updateContactStatusUseCase(ContactRepository contactRepository) {
        return new UpdateContactStatusUseCase(contactRepository);
    }

    @Bean
    public ListContactsUseCase listContactsUseCase(ContactRepository contactRepository) {
        return new ListContactsUseCase(contactRepository);
    }
}
