package org.ups.sierralabsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"org.ups.sierralabsservice", "org.ups.sierralabs"})
@EnableJpaRepositories(basePackages = "org.ups.sierralabs")
@EntityScan(basePackages = "org.ups.sierralabs")
public class SierralabsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SierralabsServiceApplication.class, args);
    }

}
