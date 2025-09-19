package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.AnalyticsDto;
import com.ipodigest.notifier.model.UserEvent;

import java.time.LocalDate;

public interface AnalyticsService {
    
    AnalyticsDto.SubscriberStats getSubscriberStats();
    
    AnalyticsDto.SubscriberStats getSubscriberGrowth(String period);
    
    AnalyticsDto.IpoPerformance getIpoPerformance();
    
    AnalyticsDto.IpoPerformance getIpoTrends(String timeframe);
    
    AnalyticsDto.EmailStats getEmailStats();
    
    AnalyticsDto.EmailStats getEmailEngagement();
    
    AnalyticsDto.SystemHealth getSystemHealth();
    
    void trackUserEvent(String eventType, Long userId, String eventData, String sessionId, String ipAddress);
    
    void trackEmailEvent(Long emailLogId, String eventType, String userAgent, String ipAddress);
}