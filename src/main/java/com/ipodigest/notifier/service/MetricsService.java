package com.ipodigest.notifier.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
public class MetricsService {
    
    private final Counter emailsSentCounter;
    private final Counter ipoDataFetchCounter;
    private final Counter subscriberRegistrationCounter;
    private final Timer emailProcessingTimer;
    private final Timer ipoDataProcessingTimer;
    private final MeterRegistry meterRegistry;
    
    private final AtomicLong activeSubscribers = new AtomicLong(0);
    private final AtomicLong totalIpos = new AtomicLong(0);
    private final AtomicLong emailQueueSize = new AtomicLong(0);
    
    public void incrementEmailsSent() {
        emailsSentCounter.increment();
    }
    
    public void incrementEmailsSent(String emailType) {
        emailsSentCounter.increment("type", emailType);
    }
    
    public void incrementIpoDataFetch() {
        ipoDataFetchCounter.increment();
    }
    
    public void incrementIpoDataFetch(String source) {
        ipoDataFetchCounter.increment("source", source);
    }
    
    public void incrementSubscriberRegistration() {
        subscriberRegistrationCounter.increment();
    }
    
    public Timer.Sample startEmailProcessingTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void stopEmailProcessingTimer(Timer.Sample sample) {
        sample.stop(emailProcessingTimer);
    }
    
    public Timer.Sample startIpoDataProcessingTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void stopIpoDataProcessingTimer(Timer.Sample sample) {
        sample.stop(ipoDataProcessingTimer);
    }
    
    public void updateActiveSubscribers(long count) {
        activeSubscribers.set(count);
        Gauge.builder("ipo_notifier_active_subscribers")
                .description("Number of active subscribers")
                .register(meterRegistry, activeSubscribers, AtomicLong::get);
    }
    
    public void updateTotalIpos(long count) {
        totalIpos.set(count);
        Gauge.builder("ipo_notifier_total_ipos")
                .description("Total number of IPOs in system")
                .register(meterRegistry, totalIpos, AtomicLong::get);
    }
    
    public void updateEmailQueueSize(long size) {
        emailQueueSize.set(size);
        Gauge.builder("ipo_notifier_email_queue_size")
                .description("Current email queue size")
                .register(meterRegistry, emailQueueSize, AtomicLong::get);
    }
}