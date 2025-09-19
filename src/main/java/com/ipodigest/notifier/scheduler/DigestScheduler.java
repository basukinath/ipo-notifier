package com.ipodigest.notifier.scheduler;

import com.ipodigest.notifier.model.DigestRun;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.DigestRunRepository;
import com.ipodigest.notifier.service.EmailService;
import com.ipodigest.notifier.service.IpoIngestionService;
import com.ipodigest.notifier.service.SubscriberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


@Component
@Slf4j
@RequiredArgsConstructor
public class DigestScheduler {
    
    private final IpoIngestionService ipoIngestionService;
    private final SubscriberService subscriberService;
    private final EmailService emailService;
    private final DigestRunRepository digestRunRepository;
    
    @Value("${app.ipo.window-days:7}")
    private int ipoWindowDays;
    

    @Scheduled(cron = "${app.scheduler.cron:0 30 1 * * *}")
    @Transactional
    public void runDailyDigest() {
        LocalDate today = LocalDate.now();
        log.info("Starting daily IPO digest for {}", today);
        
        // Check if we've already run the digest for today
        if (digestRunRepository.findByRunDate(today).isPresent()) {
            log.info("Digest for {} has already been run, skipping", today);
            return;
        }
        
        try {
            // Refresh IPO data to make sure we have the latest
            ipoIngestionService.refreshIpoData(true);
            
            // Define the window for IPOs
            LocalDate windowStart = today;
            LocalDate windowEnd = today.plusDays(ipoWindowDays);
            
            // Get active or upcoming IPOs in the window
            List<IpoEvent> ipoEvents = ipoIngestionService.fetchAndMergeAllSources(windowStart, windowEnd);
            
            if (ipoEvents.isEmpty()) {
                log.info("No IPOs found in the window {} to {}, skipping digest", windowStart, windowEnd);
                saveDigestRun(today, windowStart, windowEnd, 0, DigestRun.DigestStatus.SUCCESS, null);
                return;
            }
            
            // Get all active subscribers
            List<Subscriber> subscribers = subscriberService.findAllActiveSubscribers();
            
            if (subscribers.isEmpty()) {
                log.info("No active subscribers found, skipping digest");
                saveDigestRun(today, windowStart, windowEnd, 0, DigestRun.DigestStatus.SUCCESS, null);
                return;
            }
            
            // Create a digest run record
            DigestRun digestRun = saveDigestRun(today, windowStart, windowEnd, 0, 
                    DigestRun.DigestStatus.SUCCESS, null);
            
            // Send digest emails to each subscriber
            AtomicInteger countSent = new AtomicInteger(0);
            AtomicInteger countFailed = new AtomicInteger(0);
            
            subscribers.forEach(subscriber -> {
                try {
                    boolean sent = emailService.sendDigestEmail(subscriber, ipoEvents, digestRun);
                    if (sent) {
                        countSent.incrementAndGet();
                    } else {
                        countFailed.incrementAndGet();
                    }
                } catch (Exception e) {
                    log.error("Error sending digest email to {}: {}", 
                            subscriber.getEmail(), e.getMessage(), e);
                    countFailed.incrementAndGet();
                }
            });
            
            // Update the digest run with counts and status
            DigestRun.DigestStatus finalStatus = countFailed.get() == 0 
                    ? DigestRun.DigestStatus.SUCCESS 
                    : (countSent.get() > 0 ? DigestRun.DigestStatus.PARTIAL_SUCCESS : DigestRun.DigestStatus.ERROR);
            
            String errorSummary = countFailed.get() > 0 
                    ? String.format("%d emails failed to send", countFailed.get()) 
                    : null;
            
            digestRun.setCountSent(countSent.get());
            digestRun.setStatus(finalStatus);
            digestRun.setErrorSummary(errorSummary);
            digestRunRepository.save(digestRun);
            
            log.info("Completed daily IPO digest for {}: {} sent, {} failed", 
                    today, countSent.get(), countFailed.get());
        } catch (Exception e) {
            log.error("Error running daily IPO digest: {}", e.getMessage(), e);
            saveDigestRun(today, today, today.plusDays(ipoWindowDays), 0, 
                    DigestRun.DigestStatus.ERROR, e.getMessage());
        }
    }
    

    private DigestRun saveDigestRun(LocalDate runDate, LocalDate windowStart, LocalDate windowEnd,
                                    Integer countSent, DigestRun.DigestStatus status, String errorSummary) {
        DigestRun digestRun = DigestRun.builder()
                .runDate(runDate)
                .windowStart(windowStart)
                .windowEnd(windowEnd)
                .countSent(countSent)
                .status(status)
                .errorSummary(errorSummary)
                .build();
        return digestRunRepository.save(digestRun);
    }
}