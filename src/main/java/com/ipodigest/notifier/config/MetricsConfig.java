package com.ipodigest.notifier.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    
    @Bean
    public Counter emailsSentCounter(MeterRegistry meterRegistry) {
        return Counter.builder("ipo_notifier_emails_sent_total")
                .description("Total number of emails sent")
                .register(meterRegistry);
    }
    
    @Bean
    public Counter ipoDataFetchCounter(MeterRegistry meterRegistry) {
        return Counter.builder("ipo_notifier_data_fetch_total")
                .description("Total number of IPO data fetch operations")
                .register(meterRegistry);
    }
    
    @Bean
    public Counter subscriberRegistrationCounter(MeterRegistry meterRegistry) {
        return Counter.builder("ipo_notifier_subscriber_registrations_total")
                .description("Total number of subscriber registrations")
                .register(meterRegistry);
    }
    
    @Bean
    public Timer emailProcessingTimer(MeterRegistry meterRegistry) {
        return Timer.builder("ipo_notifier_email_processing_duration")
                .description("Time taken to process emails")
                .register(meterRegistry);
    }
    
    @Bean
    public Timer ipoDataProcessingTimer(MeterRegistry meterRegistry) {
        return Timer.builder("ipo_notifier_ipo_data_processing_duration")
                .description("Time taken to process IPO data")
                .register(meterRegistry);
    }
}