package org.ups.sierralabs.unit.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.ups.sierralabs.application.usecase.RegisterContactUseCase;
import org.ups.sierralabs.application.usecase.exception.DuplicateContactException;
import org.ups.sierralabs.domain.model.Contact;
import org.ups.sierralabs.domain.repository.ContactRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class RegisterContactUseCaseTest {

    private ContactRepository repository;
    private RegisterContactUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ContactRepository.class);
        useCase = new RegisterContactUseCase(repository);
        when(repository.findByPhone(anyString())).thenReturn(Optional.empty());
        when(repository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Given valid name+phone When registerContact Then Contact saved and returned")
    void register_validContact_returnsSavedContact() {
        Contact result = useCase.execute("Laura Martínez", "+57 310 111 2233", null);

        assertThat(result).isNotNull();
        assertThat(result.getFullName()).isEqualTo("Laura Martínez");
    }

    @Test
    @DisplayName("Given blank name When registerContact Then throws IllegalArgumentException")
    void register_blankName_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> useCase.execute("  ", "+57 310 000 0000", null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Given no phone and no email When registerContact Then throws IllegalArgumentException")
    void register_noChannel_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> useCase.execute("Ana Gómez", null, null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Given duplicate phone When registerContact Then throws DuplicateContactException")
    void register_duplicatePhone_throwsDuplicateContactException() {
        Contact existing = Contact.create("Existing", "+57 310 111 2233", null);
        when(repository.findByPhone("+57 310 111 2233")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.execute("New Person", "+57 310 111 2233", null))
            .isInstanceOf(DuplicateContactException.class)
            .hasMessageContaining("phone");
    }

    @Test
    @DisplayName("Given duplicate email When registerContact Then throws DuplicateContactException")
    void register_duplicateEmail_throwsDuplicateContactException() {
        Contact existing = Contact.create("Existing", null, "dup@ejemplo.com");
        when(repository.findByEmail("dup@ejemplo.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.execute("New Person", null, "dup@ejemplo.com"))
            .isInstanceOf(DuplicateContactException.class)
            .hasMessageContaining("email");
    }
}
