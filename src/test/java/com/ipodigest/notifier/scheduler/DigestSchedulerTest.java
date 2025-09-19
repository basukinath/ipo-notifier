package com.ipodigest.notifier.scheduler;

import com.ipodigest.notifier.model.DigestRun;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoType;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.DigestRunRepository;
import com.ipodigest.notifier.repository.SubscriberRepository;
import com.ipodigest.notifier.service.EmailService;
import com.ipodigest.notifier.service.IpoIngestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DigestSchedulerTest {

    @Mock
    private IpoIngestionService ipoIngestionService;
    
    @Mock
    private SubscriberRepository subscriberRepository;
    
    @Mock
    private DigestRunRepository digestRunRepository;
    
    @Mock
    private EmailService emailService;
    
    @InjectMocks
    private DigestScheduler digestScheduler;
    
    private List<Subscriber> activeSubscribers;
    private List<IpoEvent> upcomingIpos;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Create sample subscribers
        activeSubscribers = Arrays.asList(
            createSubscriber("user1@example.com"),
            createSubscriber("user2@example.com")
        );
        
        // Create sample IPOs
        upcomingIpos = Arrays.asList(
            createIpoEvent("ABC", "ABC Corp", LocalDate.now().plusDays(2), IpoType.MAINBOARD),
            createIpoEvent("XYZ", "XYZ Ltd", LocalDate.now().plusDays(5), IpoType.SME)
        );
        
        when(subscriberRepository.findAllActiveSubscribers()).thenReturn(activeSubscribers);
        when(ipoIngestionService.getUpcomingIpos(any(LocalDate.class), any(LocalDate.class), isNull()))
            .thenReturn(upcomingIpos);
        when(digestRunRepository.save(any(DigestRun.class))).thenAnswer(i -> i.getArgument(0));
    }
    
    @Test
    void shouldSendDailyDigestToAllActiveSubscribers() {
        // Act
        digestScheduler.sendDailyDigest();
        
        // Assert
        verify(emailService, times(2)).sendDigestEmail(anyString(), anyList(), any(DigestRun.class));
        verify(digestRunRepository).save(argThat(digestRun -> 
            digestRun.getSubscriberCount() == 2 &&
            digestRun.getIpoCount() == 2 &&
            digestRun.getStatus().equals("COMPLETED")
        ));
    }
    
    @Test
    void shouldHandleNoUpcomingIpos() {
        // Arrange
        when(ipoIngestionService.getUpcomingIpos(any(LocalDate.class), any(LocalDate.class), isNull()))
            .thenReturn(List.of());
            
        // Act
        digestScheduler.sendDailyDigest();
        
        // Assert
        verify(emailService, never()).sendDigestEmail(anyString(), anyList(), any(DigestRun.class));
        verify(digestRunRepository).save(argThat(digestRun -> 
            digestRun.getSubscriberCount() == 0 &&
            digestRun.getIpoCount() == 0 &&
            digestRun.getStatus().equals("COMPLETED") &&
            digestRun.getNotes().contains("No upcoming IPOs")
        ));
    }
    
    @Test
    void shouldHandleNoActiveSubscribers() {
        // Arrange
        when(subscriberRepository.findAllActiveSubscribers()).thenReturn(List.of());
            
        // Act
        digestScheduler.sendDailyDigest();
        
        // Assert
        verify(emailService, never()).sendDigestEmail(anyString(), anyList(), any(DigestRun.class));
        verify(digestRunRepository).save(argThat(digestRun -> 
            digestRun.getSubscriberCount() == 0 &&
            digestRun.getIpoCount() == 2 &&
            digestRun.getStatus().equals("COMPLETED") &&
            digestRun.getNotes().contains("No active subscribers")
        ));
    }
    
    @Test
    void shouldHandleExceptionDuringDigestSend() {
        // Arrange
        doThrow(new RuntimeException("Email service error")).when(emailService)
            .sendDigestEmail(anyString(), anyList(), any(DigestRun.class));
            
        // Act
        digestScheduler.sendDailyDigest();
        
        // Assert
        verify(digestRunRepository).save(argThat(digestRun -> 
            digestRun.getStatus().equals("FAILED") &&
            digestRun.getNotes().contains("Error")
        ));
    }
    
    private Subscriber createSubscriber(String email) {
        Subscriber subscriber = new Subscriber();
        subscriber.setEmail(email);
        subscriber.setVerified(true);
        subscriber.setActive(true);
        subscriber.setVerifiedAt(LocalDateTime.now().minusDays(7));
        return subscriber;
    }
    
    private IpoEvent createIpoEvent(String symbol, String companyName, LocalDate openDate, IpoType type) {
        IpoEvent ipo = new IpoEvent();
        ipo.setSymbol(symbol);
        ipo.setCompanyName(companyName);
        ipo.setOpenDate(openDate);
        ipo.setCloseDate(openDate.plusDays(3));
        ipo.setListingDate(openDate.plusDays(7));
        ipo.setPriceLow(BigDecimal.valueOf(100));
        ipo.setPriceHigh(BigDecimal.valueOf(120));
        ipo.setIsin("INE" + symbol + "01019");
        ipo.setLotSize(10);
        ipo.setIssueSize(BigDecimal.valueOf(1000000000));
        ipo.setType(type);
        return ipo;
    }
}