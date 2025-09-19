package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.SubscriberDto;
import com.ipodigest.notifier.model.Subscriber;

import java.util.List;


public interface SubscriberService {
    

    Subscriber createSubscriber(String email);
    

    Subscriber verifySubscriber(String token);
    

    boolean unsubscribe(String token);
    

    Subscriber findByEmail(String email);
    

    List<Subscriber> findAllActiveSubscribers();
    

    Subscriber updatePreferences(Long subscriberId, String preferencesJson);
    

    Subscriber regenerateVerificationToken(String email);
    

    Subscriber generateUnsubscribeToken(Subscriber subscriber);
    

    boolean emailExists(String email);
    

    SubscriberDto mapToDto(Subscriber subscriber);
}