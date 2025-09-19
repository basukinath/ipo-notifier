package com.ipodigest.notifier.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipodigest.notifier.dto.NotificationSubscriptionRequest;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.notification.ChannelType;
import com.ipodigest.notifier.notification.NotificationResult;
import com.ipodigest.notifier.service.IpoLifecycleService;
import com.ipodigest.notifier.service.IpoSubscriptionService;
import com.ipodigest.notifier.service.NotificationService;
import com.ipodigest.notifier.service.TopicNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private NotificationService notificationService;
    
    @MockBean
    private TopicNotificationService topicNotificationService;
    
    @MockBean
    private IpoSubscriptionService ipoSubscriptionService;
    
    @MockBean
    private IpoLifecycleService ipoLifecycleService;
    
    @Test
    void shouldSubscribeToIpoSuccessfully() throws Exception {
        // Given
        NotificationSubscriptionRequest request = new NotificationSubscriptionRequest();
        request.setSubscriberId(1L);
        request.setFrequency(IpoSubscription.NotificationFrequency.DAILY);
        request.setEnabledChannels(Set.of(ChannelType.EMAIL));
        
        IpoSubscription subscription = IpoSubscription.builder()
                .id(1L)
                .subscriber(Subscriber.builder().id(1L).build())
                .ipoEvent(IpoEvent.builder().id(1L).build())
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
        
        when(ipoSubscriptionService.subscribeToIpo(eq(1L), eq(1L), any()))
                .thenReturn(subscription);
        when(topicNotificationService.getTopicChannelLink(1L))
                .thenReturn("https://t.me/test_channel");
        
        // When & Then
        mockMvc.perform(post("/api/notifications/ipo/1/subscribe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Successfully subscribed to IPO notifications"))
                .andExpect(jsonPath("$.subscriptionId").value(1))
                .andExpect(jsonPath("$.topicChannel").value("https://t.me/test_channel"));
    }
    
    @Test
    void shouldUnsubscribeFromIpo() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/notifications/ipo/1/unsubscribe")
                .param("subscriberId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Successfully unsubscribed from IPO notifications"));
    }
    
    @Test
    void shouldSendIpoNotification() throws Exception {
        // Given
        when(topicNotificationService.sendIpoTopicNotification(eq(1L), eq("Test Alert"), eq("Test content"), eq(List.of())))
                .thenReturn(CompletableFuture.completedFuture(List.of()));
        
        // When & Then
        mockMvc.perform(post("/api/notifications/ipo/1/notify")
                .param("title", "Test Alert")
                .param("content", "Test content"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Notification sent to IPO subscribers"))
                .andExpect(jsonPath("$.ipoId").value(1));
    }
    
    @Test
    void shouldMarkIpoAsListed() throws Exception {
        // Given
        List<NotificationResult> mockResults = List.of(
                NotificationResult.success(ChannelType.EMAIL, "msg1", "user1")
        );
        when(ipoLifecycleService.markIpoAsListed(eq(1L), any(LocalDate.class), any(BigDecimal.class)))
                .thenReturn(CompletableFuture.completedFuture(mockResults));
        
        // When & Then
        mockMvc.perform(post("/api/notifications/ipo/1/mark-listed")
                .param("listingDate", "2024-01-15")
                .param("listingPrice", "125.50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("IPO marked as listed and final notifications sent"))
                .andExpect(jsonPath("$.ipoId").value(1))
                .andExpect(jsonPath("$.listingDate").value("2024-01-15"))
                .andExpect(jsonPath("$.listingPrice").value(125.50));
    }
    
    @Test
    void shouldGetAvailableChannels() throws Exception {
        // Given
        when(notificationService.getAvailableChannels())
                .thenReturn(List.of(ChannelType.EMAIL, ChannelType.TELEGRAM));
        
        // When & Then
        mockMvc.perform(get("/api/notifications/channels/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }
    
    @Test
    void shouldTestNotificationChannel() throws Exception {
        // Given
        NotificationResult result = NotificationResult.success(ChannelType.EMAIL, "test123", "test@example.com");
        when(notificationService.testChannel(ChannelType.EMAIL, "test@example.com"))
                .thenReturn(result);
        
        // When & Then
        mockMvc.perform(post("/api/notifications/channels/EMAIL/test")
                .param("recipient", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.channelType").value("EMAIL"))
                .andExpect(jsonPath("$.messageId").value("test123"));
    }
    
    @Test
    void shouldHandleSubscriptionError() throws Exception {
        // Given
        NotificationSubscriptionRequest request = new NotificationSubscriptionRequest();
        request.setSubscriberId(1L);
        request.setFrequency(IpoSubscription.NotificationFrequency.DAILY);
        
        when(ipoSubscriptionService.subscribeToIpo(eq(1L), eq(1L), any()))
                .thenThrow(new IllegalArgumentException("IPO not found"));
        
        // When & Then
        mockMvc.perform(post("/api/notifications/ipo/1/subscribe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("IPO not found"));
    }
}