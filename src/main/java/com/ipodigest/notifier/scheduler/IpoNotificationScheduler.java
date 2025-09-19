package com.ipodigest.notifier.scheduler;

import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.service.IpoLifecycleService;
import com.ipodigest.notifier.service.IpoSubscriptionService;
import com.ipodigest.notifier.service.TopicNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class IpoNotificationScheduler {
    
    private final IpoSubscriptionService ipoSubscriptionService;
    private final TopicNotificationService topicNotificationService;
    private final IpoLifecycleService ipoLifecycleService;
    
    @Scheduled(cron = "0 0 9 * * *") // Daily at 9 AM
    public void sendDailyIpoUpdates() {
        log.info("Starting daily IPO updates");
        
        List<IpoSubscription> subscriptions = ipoSubscriptionService.getSubscriptionsForDailyNotification();
        
        subscriptions.stream()
                .collect(java.util.stream.Collectors.groupingBy(s -> s.getIpoEvent().getId()))
                .forEach((ipoId, subs) -> {
                    try {
                        topicNotificationService.sendDailyIpoUpdates(ipoId);
                        log.info("Sent daily update for IPO {} to {} subscribers", ipoId, subs.size());
                    } catch (Exception e) {
                        log.error("Error sending daily update for IPO {}: {}", ipoId, e.getMessage());
                    }
                });
    }
    
    @Scheduled(cron = "0 30 10 * * *") // Daily at 10:30 AM
    public void processListedIpos() {
        log.info("Processing newly listed IPOs");
        ipoLifecycleService.processNewlyListedIpos();
    }
}