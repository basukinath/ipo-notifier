package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.dto.AnalyticsDto;
import com.ipodigest.notifier.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Analytics", description = "Analytics and metrics API endpoints")
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    
    @GetMapping("/subscribers/stats")
    @Operation(summary = "Get subscriber statistics", 
               description = "Retrieve comprehensive subscriber analytics including growth, engagement, and churn metrics")
    @ApiResponse(responseCode = "200", description = "Subscriber statistics retrieved successfully")
    public ResponseEntity<AnalyticsDto.SubscriberStats> getSubscriberStats() {
        return ResponseEntity.ok(analyticsService.getSubscriberStats());
    }
    
    @GetMapping("/subscribers/growth")
    @Operation(summary = "Get subscriber growth data", 
               description = "Retrieve subscriber growth metrics for a specified time period")
    @ApiResponse(responseCode = "200", description = "Subscriber growth data retrieved successfully")
    public ResponseEntity<AnalyticsDto.SubscriberStats> getSubscriberGrowth(
            @Parameter(description = "Time period (7d, 30d, 90d)", example = "30d")
            @RequestParam(defaultValue = "30d") String period) {
        return ResponseEntity.ok(analyticsService.getSubscriberGrowth(period));
    }
    
    @GetMapping("/ipos/performance")
    public ResponseEntity<AnalyticsDto.IpoPerformance> getIpoPerformance() {
        return ResponseEntity.ok(analyticsService.getIpoPerformance());
    }
    
    @GetMapping("/ipos/trends")
    public ResponseEntity<AnalyticsDto.IpoPerformance> getIpoTrends(
            @RequestParam(defaultValue = "6m") String timeframe) {
        return ResponseEntity.ok(analyticsService.getIpoTrends(timeframe));
    }
    
    @GetMapping("/emails/delivery-stats")
    public ResponseEntity<AnalyticsDto.EmailStats> getEmailDeliveryStats() {
        return ResponseEntity.ok(analyticsService.getEmailStats());
    }
    
    @GetMapping("/emails/engagement")
    public ResponseEntity<AnalyticsDto.EmailStats> getEmailEngagement() {
        return ResponseEntity.ok(analyticsService.getEmailEngagement());
    }
    
    @GetMapping("/system/health")
    public ResponseEntity<AnalyticsDto.SystemHealth> getSystemHealth() {
        return ResponseEntity.ok(analyticsService.getSystemHealth());
    }
    
    @PostMapping("/events/track")
    @Operation(summary = "Track user event", 
               description = "Record user interaction events for analytics")
    @ApiResponse(responseCode = "200", description = "Event tracked successfully")
    public ResponseEntity<Void> trackEvent(
            @Parameter(description = "Type of event", example = "PAGE_VIEW", required = true)
            @RequestParam String eventType,
            @Parameter(description = "User ID", example = "123")
            @RequestParam(required = false) Long userId,
            @Parameter(description = "Event data in JSON format", example = "{\"page\":\"/ipos\"}")
            @RequestParam(required = false) String eventData,
            @Parameter(description = "Session ID")
            @RequestParam(required = false) String sessionId,
            @RequestHeader(value = "X-Forwarded-For", required = false) String ipAddress) {
        
        analyticsService.trackUserEvent(eventType, userId, eventData, sessionId, ipAddress);
        return ResponseEntity.ok().build();
    }
}