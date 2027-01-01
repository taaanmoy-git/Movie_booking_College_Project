package com.college.moviebooking.config;

import com.college.moviebooking.repository.BookingAuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatabaseTriggerConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseTriggerConfig.class);

    private static final String TRIGGER_NAME = "trg_booking_canceled";

    @Bean
    public ApplicationRunner createBookingTrigger(BookingAuditRepository repository) {

        return args -> {
            log.info("Checking booking deletion trigger...");

            if (repository.checkTrigger(TRIGGER_NAME) > 0) {
                log.info("Trigger '{}' already exists.", TRIGGER_NAME);
                return;
            }

            try {
                repository.createBookingTrigger();
                log.info("Trigger '{}' created successfully.", TRIGGER_NAME);
            } catch (Exception e) {
                log.error("Failed to create trigger '{}'.", TRIGGER_NAME, e);
                throw e;
            }
        };
    }
}