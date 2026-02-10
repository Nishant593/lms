package org.lms.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "org.lms")
@EnableJpaRepositories(basePackages = "org.lms.repository")
@EntityScan(basePackages = "org.lms.model")
public class LmsNotifierApplication {
    public static void main(String[] args) {
        SpringApplication.run(LmsNotifierApplication.class, args);
    }
}