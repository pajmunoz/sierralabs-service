package org.ups.sierralabs.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.ups.sierralabsservice.SierralabsServiceApplication;
import org.ups.sierralabs.adapters.out.persistence.ContactJpaRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = SierralabsServiceApplication.class)
@ActiveProfiles("test")
class ApplicationContextIT {

    @Autowired
    private ContactJpaRepository contactJpaRepository;

    @Test
    @DisplayName("Given test profile When context loads Then seed data from data-test.sql is present")
    void contextLoads_seedDataPresent() {
        assertThat(contactJpaRepository.count()).isGreaterThanOrEqualTo(3);
    }
}
