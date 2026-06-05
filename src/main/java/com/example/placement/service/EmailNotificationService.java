package com.example.placement.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    public void sendApplicationSubmitted(String email, String jobTitle) {
        log.info("Email notification to {}: application submitted for {}", email, jobTitle);
    }

    public void sendApplicationStatusUpdated(String email, String jobTitle, String status) {
        log.info("Email notification to {}: application for {} is now {}", email, jobTitle, status);
    }
}
