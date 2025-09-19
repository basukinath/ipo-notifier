package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.dto.AnalyticsDto;
import com.ipodigest.notifier.model.EmailEngagement;
import com.ipodigest.notifier.model.UserEvent;
import com.ipodigest.notifier.repository.*;
import com.ipodigest.notifier.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {
    
    private final SubscriberRepository subscriberRepository;
    private final IpoEventRepository ipoEventRepository;
    private final EmailLogRepository emailLogRepository;
    private final UserEventRepository userEventRepository;
    private final EmailEngagementRepository emailEngagementRepository;
    private final IpoPerformanceMetricsRepository ipoPerformanceRepository;
    
    @Override
    public AnalyticsDto.SubscriberStats getSubscriberStats() {
        long totalSubscribers = subscriberRepository.count();
        long activeSubscribers = subscriberRepository.findAllActiveSubscribers().size();
        long verifiedSubscribers = subscriberRepository.countByVerifiedTrue();
        
        BigDecimal verificationRate = totalSubscribers > 0 ? 
            BigDecimal.valueOf(verifiedSubscribers * 100.0 / totalSubscribers).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
        
        BigDecimal churnRate = calculateChurnRate();
        List<AnalyticsDto.GrowthData> growthData = getSubscriberGrowthData(30);
        
        return AnalyticsDto.SubscriberStats.builder()
                .totalSubscribers(totalSubscribers)
                .activeSubscribers(activeSubscribers)
                .verifiedSubscribers(verifiedSubscribers)
                .verificationRate(verificationRate)
                .churnRate(churnRate)
                .growthData(growthData)
                .build();
    }
    
    @Override
    public AnalyticsDto.SubscriberStats getSubscriberGrowth(String period) {
        int days = parsePeriod(period);
        List<AnalyticsDto.GrowthData> growthData = getSubscriberGrowthData(days);
        
        return AnalyticsDto.SubscriberStats.builder()
                .growthData(growthData)
                .build();
    }
    
    @Override
    public AnalyticsDto.IpoPerformance getIpoPerformance() {
        long totalIpos = ipoEventRepository.count();
        BigDecimal averageListingGains = calculateAverageListingGains();
        BigDecimal successRate = calculateIpoSuccessRate();
        Map<String, Long> sectorDistribution = getSectorDistribution();
        List<AnalyticsDto.PerformanceData> performanceData = getIpoPerformanceData();
        
        return AnalyticsDto.IpoPerformance.builder()
                .totalIpos(totalIpos)
                .averageListingGains(averageListingGains)
                .successRate(successRate)
                .sectorDistribution(sectorDistribution)
                .performanceData(performanceData)
                .build();
    }
    
    @Override
    public AnalyticsDto.IpoPerformance getIpoTrends(String timeframe) {
        int months = parseTimeframe(timeframe);
        LocalDate startDate = LocalDate.now().minusMonths(months);
        
        List<AnalyticsDto.PerformanceData> performanceData = ipoPerformanceRepository
                .findByListingDateAfter(startDate)
                .stream()
                .map(metrics -> AnalyticsDto.PerformanceData.builder()
                        .companyName("IPO " + metrics.getIpoId())
                        .listingGains(calculateListingGains(metrics.getListingPrice(), metrics.getFirstDayClose()))
                        .subscriptionRate(metrics.getSubscriptionRate())
                        .listingDate(metrics.getListingDate())
                        .build())
                .collect(Collectors.toList());
        
        return AnalyticsDto.IpoPerformance.builder()
                .performanceData(performanceData)
                .build();
    }
    
    @Override
    public AnalyticsDto.EmailStats getEmailStats() {
        long totalEmailsSent = emailLogRepository.count();
        BigDecimal deliveryRate = calculateDeliveryRate();
        BigDecimal openRate = calculateOpenRate();
        BigDecimal clickRate = calculateClickRate();
        BigDecimal bounceRate = calculateBounceRate();
        List<AnalyticsDto.EngagementData> engagementData = getEmailEngagementData(30);
        
        return AnalyticsDto.EmailStats.builder()
                .totalEmailsSent(totalEmailsSent)
                .deliveryRate(deliveryRate)
                .openRate(openRate)
                .clickRate(clickRate)
                .bounceRate(bounceRate)
                .engagementData(engagementData)
                .build();
    }
    
    @Override
    public AnalyticsDto.EmailStats getEmailEngagement() {
        return getEmailStats();
    }
    
    @Override
    public AnalyticsDto.SystemHealth getSystemHealth() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("database_connections", "healthy");
        metrics.put("external_apis", "operational");
        metrics.put("memory_usage", "75%");
        metrics.put("cpu_usage", "45%");
        
        return AnalyticsDto.SystemHealth.builder()
                .apiResponseTime(BigDecimal.valueOf(150.5))
                .uptime(BigDecimal.valueOf(99.9))
                .errorRate(BigDecimal.valueOf(0.1))
                .totalRequests(1000000L)
                .metrics(metrics)
                .build();
    }
    
    @Override
    public void trackUserEvent(String eventType, Long userId, String eventData, String sessionId, String ipAddress) {
        UserEvent event = UserEvent.builder()
                .eventType(eventType)
                .userId(userId)
                .eventData(eventData)
                .sessionId(sessionId)
                .ipAddress(ipAddress)
                .build();
        
        userEventRepository.save(event);
        log.debug("Tracked user event: {} for user: {}", eventType, userId);
    }
    
    @Override
    public void trackEmailEvent(Long emailLogId, String eventType, String userAgent, String ipAddress) {
        EmailEngagement engagement = EmailEngagement.builder()
                .emailLogId(emailLogId)
                .eventType(EmailEngagement.EventType.valueOf(eventType.toUpperCase()))
                .userAgent(userAgent)
                .ipAddress(ipAddress)
                .build();
        
        emailEngagementRepository.save(engagement);
        log.debug("Tracked email event: {} for email: {}", eventType, emailLogId);
    }
    
    private BigDecimal calculateChurnRate() {
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        long unsubscribesLast30Days = subscriberRepository.countUnsubscribesAfter(thirtyDaysAgo.atStartOfDay());
        long totalActiveStart = subscriberRepository.countActiveSubscribersAt(thirtyDaysAgo.atStartOfDay());
        
        return totalActiveStart > 0 ? 
            BigDecimal.valueOf(unsubscribesLast30Days * 100.0 / totalActiveStart).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
    }
    
    private List<AnalyticsDto.GrowthData> getSubscriberGrowthData(int days) {
        List<AnalyticsDto.GrowthData> growthData = new ArrayList<>();
        
        for (int i = days; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
            
            long newSubscribers = subscriberRepository.countByCreatedAtBetween(startOfDay, endOfDay);
            long totalSubscribers = subscriberRepository.countByCreatedAtBefore(endOfDay);
            long unsubscribes = subscriberRepository.countUnsubscribesBetween(startOfDay, endOfDay);
            
            growthData.add(AnalyticsDto.GrowthData.builder()
                    .date(date)
                    .newSubscribers(newSubscribers)
                    .totalSubscribers(totalSubscribers)
                    .unsubscribes(unsubscribes)
                    .build());
        }
        
        return growthData;
    }
    
    private BigDecimal calculateAverageListingGains() {
        return ipoPerformanceRepository.findAll()
                .stream()
                .map(metrics -> calculateListingGains(metrics.getListingPrice(), metrics.getFirstDayClose()))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(1, ipoPerformanceRepository.count())), 2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateListingGains(BigDecimal listingPrice, BigDecimal firstDayClose) {
        if (listingPrice == null || firstDayClose == null || listingPrice.equals(BigDecimal.ZERO)) {
            return null;
        }
        return firstDayClose.subtract(listingPrice)
                .divide(listingPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
    }
    
    private BigDecimal calculateIpoSuccessRate() {
        long totalIpos = ipoPerformanceRepository.count();
        long successfulIpos = ipoPerformanceRepository.countSuccessfulIpos();
        
        return totalIpos > 0 ? 
            BigDecimal.valueOf(successfulIpos * 100.0 / totalIpos).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
    }
    
    private Map<String, Long> getSectorDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("Technology", 15L);
        distribution.put("Healthcare", 8L);
        distribution.put("Finance", 12L);
        distribution.put("Manufacturing", 6L);
        distribution.put("Others", 9L);
        return distribution;
    }
    
    private List<AnalyticsDto.PerformanceData> getIpoPerformanceData() {
        return ipoPerformanceRepository.findTop10ByOrderByListingDateDesc()
                .stream()
                .map(metrics -> AnalyticsDto.PerformanceData.builder()
                        .companyName("Company " + metrics.getIpoId())
                        .listingGains(calculateListingGains(metrics.getListingPrice(), metrics.getFirstDayClose()))
                        .subscriptionRate(metrics.getSubscriptionRate())
                        .listingDate(metrics.getListingDate())
                        .build())
                .collect(Collectors.toList());
    }
    
    private BigDecimal calculateDeliveryRate() {
        long totalSent = emailEngagementRepository.countByEventType(EmailEngagement.EventType.SENT);
        long delivered = emailEngagementRepository.countByEventType(EmailEngagement.EventType.DELIVERED);
        
        return totalSent > 0 ? 
            BigDecimal.valueOf(delivered * 100.0 / totalSent).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
    }
    
    private BigDecimal calculateOpenRate() {
        long delivered = emailEngagementRepository.countByEventType(EmailEngagement.EventType.DELIVERED);
        long opened = emailEngagementRepository.countByEventType(EmailEngagement.EventType.OPENED);
        
        return delivered > 0 ? 
            BigDecimal.valueOf(opened * 100.0 / delivered).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
    }
    
    private BigDecimal calculateClickRate() {
        long opened = emailEngagementRepository.countByEventType(EmailEngagement.EventType.OPENED);
        long clicked = emailEngagementRepository.countByEventType(EmailEngagement.EventType.CLICKED);
        
        return opened > 0 ? 
            BigDecimal.valueOf(clicked * 100.0 / opened).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
    }
    
    private BigDecimal calculateBounceRate() {
        long totalSent = emailEngagementRepository.countByEventType(EmailEngagement.EventType.SENT);
        long bounced = emailEngagementRepository.countByEventType(EmailEngagement.EventType.BOUNCED);
        
        return totalSent > 0 ? 
            BigDecimal.valueOf(bounced * 100.0 / totalSent).setScale(2, RoundingMode.HALF_UP) : 
            BigDecimal.ZERO;
    }
    
    private List<AnalyticsDto.EngagementData> getEmailEngagementData(int days) {
        List<AnalyticsDto.EngagementData> engagementData = new ArrayList<>();
        
        for (int i = days; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();
            
            long sent = emailEngagementRepository.countByEventTypeAndTimestampBetween(
                    EmailEngagement.EventType.SENT, startOfDay, endOfDay);
            long delivered = emailEngagementRepository.countByEventTypeAndTimestampBetween(
                    EmailEngagement.EventType.DELIVERED, startOfDay, endOfDay);
            long opened = emailEngagementRepository.countByEventTypeAndTimestampBetween(
                    EmailEngagement.EventType.OPENED, startOfDay, endOfDay);
            long clicked = emailEngagementRepository.countByEventTypeAndTimestampBetween(
                    EmailEngagement.EventType.CLICKED, startOfDay, endOfDay);
            
            engagementData.add(AnalyticsDto.EngagementData.builder()
                    .date(date)
                    .sent(sent)
                    .delivered(delivered)
                    .opened(opened)
                    .clicked(clicked)
                    .build());
        }
        
        return engagementData;
    }
    
    private int parsePeriod(String period) {
        if (period == null) return 30;
        return switch (period.toLowerCase()) {
            case "7d" -> 7;
            case "30d" -> 30;
            case "90d" -> 90;
            default -> 30;
        };
    }
    
    private int parseTimeframe(String timeframe) {
        if (timeframe == null) return 6;
        return switch (timeframe.toLowerCase()) {
            case "3m" -> 3;
            case "6m" -> 6;
            case "12m" -> 12;
            default -> 6;
        };
    }
}