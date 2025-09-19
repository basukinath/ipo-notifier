package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.AnalyticsDto;
import com.ipodigest.notifier.repository.*;
import com.ipodigest.notifier.service.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private SubscriberRepository subscriberRepository;
    
    @Mock
    private IpoEventRepository ipoEventRepository;
    
    @Mock
    private EmailLogRepository emailLogRepository;
    
    @Mock
    private UserEventRepository userEventRepository;
    
    @Mock
    private EmailEngagementRepository emailEngagementRepository;
    
    @Mock
    private IpoPerformanceMetricsRepository ipoPerformanceRepository;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsServiceImpl(
                subscriberRepository,
                ipoEventRepository,
                emailLogRepository,
                userEventRepository,
                emailEngagementRepository,
                ipoPerformanceRepository
        );
    }

    @Test
    void getSubscriberStats_ShouldReturnValidStats() {
        when(subscriberRepository.count()).thenReturn(100L);
        when(subscriberRepository.findAllActiveSubscribers()).thenReturn(Collections.emptyList());
        when(subscriberRepository.countByVerifiedTrue()).thenReturn(80L);

        AnalyticsDto.SubscriberStats stats = analyticsService.getSubscriberStats();

        assertNotNull(stats);
        assertEquals(100L, stats.getTotalSubscribers());
        assertEquals(80L, stats.getVerifiedSubscribers());
    }

    @Test
    void trackUserEvent_ShouldSaveEvent() {
        analyticsService.trackUserEvent("PAGE_VIEW", 1L, "{\"page\":\"/test\"}", "session123", "127.0.0.1");
        
        verify(userEventRepository, times(1)).save(any());
    }
}