package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.model.DigestRun;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.Subscriber;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.ipodigest.notifier.repository.DigestRunRepository;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.repository.SubscriberRepository;
import com.ipodigest.notifier.config.MDCConfig;
import com.ipodigest.notifier.service.EmailService;
import com.ipodigest.notifier.service.IpoIngestionService;
import com.ipodigest.notifier.service.MetricsService;
import com.ipodigest.notifier.service.SubscriberService;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admin", description = "Administrative operations and system management")
public class AdminController {
    
    private final IpoIngestionService ipoIngestionService;
    private final SubscriberService subscriberService;
    private final EmailService emailService;
    private final DigestRunRepository digestRunRepository;
    private final SubscriberRepository subscriberRepository;
    private final IpoEventRepository ipoEventRepository;
    private final MetricsService metricsService;
    

    @GetMapping("/digest/preview")
    @Operation(summary = "Preview digest email", 
               description = "Generate and preview the digest email content without sending")
    @ApiResponse(responseCode = "200", description = "Digest preview generated successfully")
    public ResponseEntity<String> previewDigest() {
        log.info("Generating preview of digest email");
        
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(7);
        
        // Get IPOs for the next 7 days
        List<IpoEvent> ipos = ipoIngestionService.fetchAndMergeAllSources(today, endDate);
        
        // Generate digest content
        String htmlContent = emailService.generateDigestEmailContent(ipos);
        
        return ResponseEntity.ok(htmlContent);
    }
    

    @PostMapping("/digest/test")
    @Operation(summary = "Send test digest email", 
               description = "Send a test digest email to specified email address")
    @ApiResponse(responseCode = "200", description = "Test digest sent successfully")
    public ResponseEntity<?> sendTestDigest(
            @Parameter(description = "Email address to send test digest", example = "basuki@basuki.com", required = true)
            @RequestParam String email) {
        log.info("Sending test digest email to: {}", email);
        
        try {
            LocalDate today = LocalDate.now();
            LocalDate endDate = today.plusDays(7);
            
            // Get IPOs for the next 7 days
            List<IpoEvent> ipos = ipoIngestionService.fetchAndMergeAllSources(today, endDate);
            
            // Send test email
            boolean sent = emailService.sendTestDigestEmail(email, ipos);
            
            if (sent) {
                return ResponseEntity.ok(Map.of(
                        "message", "Test digest email sent successfully",
                        "recipient", email
                ));
            } else {
                return ResponseEntity.internalServerError().body(Map.of(
                        "message", "Failed to send test digest email",
                        "recipient", email
                ));
            }
        } catch (Exception e) {
            log.error("Error sending test digest email: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "message", "Error sending test digest email: " + e.getMessage(),
                    "recipient", email
            ));
        }
    }
    

    @PostMapping("/digest/send")
    public ResponseEntity<?> sendManualDigest() {
        Timer.Sample sample = metricsService.startEmailProcessingTimer();
        MDCConfig.setUserId("admin");
        log.info("Manually running digest for all subscribers");
        
        try {
            LocalDate today = LocalDate.now();
            LocalDate endDate = today.plusDays(7);
            
            // Check if we've already run a digest today
            Optional<DigestRun> existingRun = digestRunRepository.findByRunDate(today);
            if (existingRun.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "A digest has already been run today",
                        "runId", existingRun.get().getId()
                ));
            }
            
            // Get IPOs for the next 7 days
            List<IpoEvent> ipos = ipoIngestionService.fetchAndMergeAllSources(today, endDate);
            
            if (ipos.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "No IPOs found for the next 7 days"
                ));
            }
            
            // Get active subscribers
            List<Subscriber> subscribers = subscriberService.findAllActiveSubscribers();
            
            if (subscribers.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "No active subscribers found"
                ));
            }
            
            // Create digest run record
            DigestRun digestRun = DigestRun.builder()
                    .runDate(today)
                    .windowStart(today)
                    .windowEnd(endDate)
                    .status(DigestRun.DigestStatus.SUCCESS)
                    .build();
            
            digestRun = digestRunRepository.save(digestRun);
            
            // Send emails to all subscribers
            int sent = 0;
            int failed = 0;
            
            for (Subscriber subscriber : subscribers) {
                try {
                    boolean success = emailService.sendDigestEmail(subscriber, ipos, digestRun);
                    if (success) {
                        sent++;
                    } else {
                        failed++;
                    }
                } catch (Exception e) {
                    log.error("Error sending digest to {}: {}", subscriber.getEmail(), e.getMessage());
                    failed++;
                }
            }
            
            // Update digest run record
            digestRun.setCountSent(sent);
            if (failed > 0) {
                digestRun.setStatus(sent > 0 ? DigestRun.DigestStatus.PARTIAL_SUCCESS : DigestRun.DigestStatus.ERROR);
                digestRun.setErrorSummary(failed + " emails failed to send");
            }
            digestRunRepository.save(digestRun);
            
            metricsService.incrementEmailsSent();
            metricsService.stopEmailProcessingTimer(sample);
            
            Map<String, Object> response = new HashMap<>();
            response.put("runId", digestRun.getId());
            response.put("sent", sent);
            response.put("failed", failed);
            response.put("status", digestRun.getStatus());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error running manual digest: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "message", "Error running manual digest: " + e.getMessage()
            ));
        } finally {
            MDCConfig.clearUserId();
        }
    }
    

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Subscriber stats
        long totalSubscribers = subscriberRepository.count();
        long activeSubscribers = subscriberService.findAllActiveSubscribers().size();
        long pendingVerification = totalSubscribers - activeSubscribers - 
                subscriberRepository.findAll().stream()
                .filter(Subscriber::getUnsubscribed)
                .count();
        
        Map<String, Object> subscriberStats = new HashMap<>();
        subscriberStats.put("total", totalSubscribers);
        subscriberStats.put("active", activeSubscribers);
        subscriberStats.put("pendingVerification", pendingVerification);
        
        stats.put("subscribers", subscriberStats);
        
        // IPO stats
        long totalIpos = ipoEventRepository.count();
        long upcomingIpos = ipoEventRepository.findByStatusOrderByOpenDateAsc(IpoEvent.IpoStatus.UPCOMING).size();
        long openIpos = ipoEventRepository.findByStatusOrderByOpenDateAsc(IpoEvent.IpoStatus.OPEN).size();
        
        Map<String, Object> ipoStats = new HashMap<>();
        ipoStats.put("total", totalIpos);
        ipoStats.put("upcoming", upcomingIpos);
        ipoStats.put("open", openIpos);
        
        stats.put("ipos", ipoStats);
        
        // Digest stats
        long totalDigests = digestRunRepository.count();
        Optional<DigestRun> lastDigest = digestRunRepository.findFirstByStatusOrderByRunDateDesc(DigestRun.DigestStatus.SUCCESS);
        
        Map<String, Object> digestStats = new HashMap<>();
        digestStats.put("total", totalDigests);
        if (lastDigest.isPresent()) {
            digestStats.put("lastRun", lastDigest.get().getRunDate());
            digestStats.put("lastSent", lastDigest.get().getCountSent());
        }
        
        stats.put("digests", digestStats);
        
        return ResponseEntity.ok(stats);
    }
}