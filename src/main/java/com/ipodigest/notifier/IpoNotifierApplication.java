package com.ipodigest.notifier;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * IPO Notifier Application - Built by Basuki
 * 
 * @author Basuki (bsknath@gmail.com)
 * @version 1.0.0
 * @since 2024
 * 
 * A comprehensive IPO notification and analytics platform
 * featuring real-time updates, AI predictions, and multi-channel notifications.
 */
@SpringBootApplication
@EnableScheduling
public class IpoNotifierApplication {

    public static void main(String[] args) {
        SpringApplication.run(IpoNotifierApplication.class, args);
    }
}