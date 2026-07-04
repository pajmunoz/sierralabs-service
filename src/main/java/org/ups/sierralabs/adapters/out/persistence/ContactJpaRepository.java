package org.ups.sierralabs.adapters.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.sierralabs.domain.model.ContactStatus;

import java.util.Optional;
import java.util.UUID;

public interface ContactJpaRepository extends JpaRepository<ContactJpaEntity, UUID> {

    Optional<ContactJpaEntity> findByPhone(String phone);

    Optional<ContactJpaEntity> findByEmail(String email);

    Page<ContactJpaEntity> findByStatus(ContactStatus status, Pageable pageable);
}
