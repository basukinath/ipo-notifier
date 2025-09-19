package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.notification.NotificationMessage;
import com.ipodigest.notifier.notification.NotificationResult;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.repository.IpoSubscriptionRepository;
import com.ipodigest.notifier.service.IpoLifecycleService;
import com.ipodigest.notifier.service.TopicNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class IpoLifecycleServiceImpl implements IpoLifecycleService {
    
    private final IpoEventRepository ipoEventRepository;
    private final IpoSubscriptionRepository ipoSubscriptionRepository;
    private final TopicNotificationService topicNotificationService;
    
    @Override
    @Transactional
    @Async("lifecycleTaskExecutor")
    public CompletableFuture<List<NotificationResult>> markIpoAsListed(
            Long ipoEventId, 
            LocalDate listingDate, 
            BigDecimal listingPrice) {
        
        IpoEvent ipoEvent = ipoEventRepository.findById(ipoEventId)
                .orElseThrow(() -> new IllegalArgumentException("IPO not found: " + ipoEventId));
        
        ipoEvent.setStatus(IpoEvent.IpoStatus.LISTED);
        ipoEvent.setListingDate(listingDate);
        ipoEvent.setListingPrice(listingPrice);
        ipoEventRepository.save(ipoEvent);
        
        log.info("Marked IPO {} as listed on {} at price {}", 
                ipoEvent.getCompanyName(), listingDate, listingPrice);
        
        return sendFinalNotification(ipoEvent)
                .thenApply(results -> {
                    deactivateIpoSubscriptions(ipoEventId);
                    return results;
                });
    }
    
    @Override
    @Async("lifecycleTaskExecutor")
    public CompletableFuture<List<NotificationResult>> sendFinalNotification(IpoEvent ipoEvent) {
        String content = buildFinalNotificationContent(ipoEvent);
        
        return topicNotificationService.sendIpoTopicNotification(
                ipoEvent.getId(),
                "🎉 IPO Listed Successfully!",
                content,
                List.of()
        ).thenApply(results -> {
            // Mark final notification as sent
            ipoEvent.setFinalNotificationSent(true);
            ipoEventRepository.save(ipoEvent);
            
            log.info("Sent final notification for IPO {} to {} subscribers", 
                    ipoEvent.getCompanyName(), results.size());
            return results;
        });
    }
    
    @Override
    @Transactional
    public void deactivateIpoSubscriptions(Long ipoEventId) {
        List<IpoSubscription> subscriptions = ipoSubscriptionRepository.findByIpoEventIdAndActiveTrue(ipoEventId);
        
        subscriptions.forEach(subscription -> subscription.setActive(false));
        ipoSubscriptionRepository.saveAll(subscriptions);
        
        log.info("Deactivated {} subscriptions for IPO {}", subscriptions.size(), ipoEventId);
    }
    
    @Override
    @Scheduled(cron = "0 0 10 * * *") // Daily at 10 AM
    @Transactional
    public void processNewlyListedIpos() {
        List<IpoEvent> iposNeedingFinalNotification = getIposNeedingFinalNotification();
        
        for (IpoEvent ipo : iposNeedingFinalNotification) {
            try {
                sendFinalNotification(ipo);
                deactivateIpoSubscriptions(ipo.getId());
            } catch (Exception e) {
                log.error("Error processing final notification for IPO {}: {}", 
                        ipo.getCompanyName(), e.getMessage(), e);
            }
        }
    }
    
    @Override
    public List<IpoEvent> getIposNeedingFinalNotification() {
        return ipoEventRepository.findByStatusAndFinalNotificationSentFalse(IpoEvent.IpoStatus.LISTED);
    }
    
    private String buildFinalNotificationContent(IpoEvent ipoEvent) {
        StringBuilder content = new StringBuilder();
        
        content.append("🎉 CONGRATULATIONS! 🎉\n\n");
        content.append("The ").append(ipoEvent.getCompanyName()).append(" IPO has been successfully listed!\n\n");
        
        content.append("📊 LISTING DETAILS:\n");
        if (ipoEvent.getListingDate() != null) {
            content.append("• Listing Date: ").append(ipoEvent.getListingDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))).append("\n");
        }
        
        if (ipoEvent.getListingPrice() != null) {
            content.append("• Listing Price: ₹").append(ipoEvent.getListingPrice()).append("\n");
        }
        
        if (ipoEvent.getPriceBandMax() != null && ipoEvent.getListingPrice() != null) {
            BigDecimal premium = ipoEvent.getListingPrice().subtract(ipoEvent.getPriceBandMax());
            BigDecimal premiumPercent = premium.divide(ipoEvent.getPriceBandMax(), 2, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            
            if (premium.compareTo(BigDecimal.ZERO) > 0) {
                content.append("• Premium: ₹").append(premium).append(" (").append(premiumPercent).append("%)\n");
            } else {
                content.append("• Discount: ₹").append(premium.abs()).append(" (").append(premiumPercent.abs()).append("%)\n");
            }
        }
        
        content.append("\n📢 IMPORTANT NOTICE:\n");
        content.append("This concludes our IPO tracking for ").append(ipoEvent.getCompanyName()).append(". ");
        content.append("You will no longer receive updates for this IPO.\n\n");
        
        content.append("Thank you for using IPO Notifier! 🙏\n");
        content.append("Continue tracking other upcoming IPOs on our platform.");
        
        return content.toString();
    }
}