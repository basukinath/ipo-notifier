package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class IpoSubscriptionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private IpoSubscriptionRepository ipoSubscriptionRepository;
    
    private Subscriber subscriber;
    private IpoEvent ipoEvent;
    
    @BeforeEach
    void setUp() {
        subscriber = Subscriber.builder()
                .email("test@example.com")
                .verified(true)
                .unsubscribed(false)
                .build();
        subscriber = entityManager.persistAndFlush(subscriber);
        
        ipoEvent = IpoEvent.builder()
                .companyName("Test Company")
                .symbol("TEST")
                .type(IpoEvent.IpoType.MAINBOARD)
                .status(IpoEvent.IpoStatus.UPCOMING)
                .openDate(LocalDate.now().plusDays(5))
                .priceBandMin(BigDecimal.valueOf(100))
                .priceBandMax(BigDecimal.valueOf(120))
                .hashFingerprint("test-hash")
                .build();
        ipoEvent = entityManager.persistAndFlush(ipoEvent);
    }
    
    @Test
    void shouldFindActiveSubscriptionsBySubscriberId() {
        IpoSubscription activeSubscription = IpoSubscription.builder()
                .subscriber(subscriber)
                .ipoEvent(ipoEvent)
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
        entityManager.persistAndFlush(activeSubscription);
        
        List<IpoSubscription> result = ipoSubscriptionRepository.findBySubscriberIdAndActiveTrue(subscriber.getId());
        
        assertEquals(1, result.size());
        assertTrue(result.get(0).getActive());
    }
    
    @Test
    void shouldCountActiveSubscriptionsByIpoId() {
        IpoSubscription subscription = IpoSubscription.builder()
                .subscriber(subscriber)
                .ipoEvent(ipoEvent)
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
        entityManager.persistAndFlush(subscription);
        
        long count = ipoSubscriptionRepository.countByIpoEventIdAndActiveTrue(ipoEvent.getId());
        
        assertEquals(1, count);
    }
}