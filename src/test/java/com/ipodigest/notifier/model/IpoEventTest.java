package com.ipodigest.notifier.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IpoEventTest {

    @Test
    void shouldReturnTrueWhenIpoIsListed() {
        IpoEvent ipo = IpoEvent.builder()
                .status(IpoEvent.IpoStatus.LISTED)
                .build();
        
        assertTrue(ipo.isListed());
    }
    
    @Test
    void shouldReturnFalseWhenIpoIsNotListed() {
        IpoEvent ipo = IpoEvent.builder()
                .status(IpoEvent.IpoStatus.UPCOMING)
                .build();
        
        assertFalse(ipo.isListed());
    }
    
    @Test
    void shouldSendFinalNotificationWhenListedAndNotSent() {
        IpoEvent ipo = IpoEvent.builder()
                .status(IpoEvent.IpoStatus.LISTED)
                .finalNotificationSent(false)
                .build();
        
        assertTrue(ipo.shouldSendFinalNotification());
    }
    
    @Test
    void shouldNotSendFinalNotificationWhenAlreadySent() {
        IpoEvent ipo = IpoEvent.builder()
                .status(IpoEvent.IpoStatus.LISTED)
                .finalNotificationSent(true)
                .build();
        
        assertFalse(ipo.shouldSendFinalNotification());
    }
    
    @Test
    void shouldNotSendFinalNotificationWhenNotListed() {
        IpoEvent ipo = IpoEvent.builder()
                .status(IpoEvent.IpoStatus.UPCOMING)
                .finalNotificationSent(false)
                .build();
        
        assertFalse(ipo.shouldSendFinalNotification());
    }
}