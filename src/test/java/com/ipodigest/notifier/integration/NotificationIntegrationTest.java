package com.ipodigest.notifier.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipodigest.notifier.dto.NotificationSubscriptionRequest;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.notification.ChannelType;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.repository.IpoSubscriptionRepository;
import com.ipodigest.notifier.repository.SubscriberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class NotificationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private SubscriberRepository subscriberRepository;
    
    @Autowired
    private IpoEventRepository ipoEventRepository;
    
    @Autowired
    private IpoSubscriptionRepository ipoSubscriptionRepository;
    
    private Subscriber testSubscriber;
    private IpoEvent testIpo;
    
    @BeforeEach
    void setUp() {
        testSubscriber = Subscriber.builder()
                .email("test@example.com")
                .verified(true)
                .unsubscribed(false)
                .build();
        testSubscriber = subscriberRepository.save(testSubscriber);
        
        testIpo = IpoEvent.builder()
                .companyName("Test Company Ltd")
                .symbol("TEST")
                .type(IpoEvent.IpoType.MAINBOARD)
                .openDate(LocalDate.now().plusDays(5))
                .closeDate(LocalDate.now().plusDays(7))
                .priceBandMin(BigDecimal.valueOf(100))
                .priceBandMax(BigDecimal.valueOf(120))
                .status(IpoEvent.IpoStatus.UPCOMING)
                .hashFingerprint("test-fingerprint-123")
                .build();
        testIpo = ipoEventRepository.save(testIpo);
    }
    
    @Test
    void shouldCreateIpoSubscriptionEndToEnd() throws Exception {
        NotificationSubscriptionRequest request = new NotificationSubscriptionRequest();
        request.setSubscriberId(testSubscriber.getId());
        request.setFrequency(IpoSubscription.NotificationFrequency.DAILY);
        request.setEnabledChannels(Set.of(ChannelType.EMAIL));
        
        mockMvc.perform(post("/api/notifications/ipo/{ipoId}/subscribe", testIpo.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Successfully subscribed to IPO notifications"))
                .andExpect(jsonPath("$.subscriptionId").exists());
        
        var subscriptions = ipoSubscriptionRepository.findBySubscriberIdAndActiveTrue(testSubscriber.getId());
        assertEquals(1, subscriptions.size());
        
        IpoSubscription subscription = subscriptions.get(0);
        assertEquals(testSubscriber.getId(), subscription.getSubscriber().getId());
        assertEquals(testIpo.getId(), subscription.getIpoEvent().getId());
        assertTrue(subscription.getActive());
    }
}