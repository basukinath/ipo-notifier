package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.DigestRun;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.Subscriber;

import java.util.List;


public interface EmailService {
    

    boolean sendVerificationEmail(Subscriber subscriber);
    

    boolean sendDigestEmail(Subscriber subscriber, List<IpoEvent> ipoEvents, DigestRun digestRun);
    

    String generateDigestEmailContent(List<IpoEvent> ipoEvents);
    

    boolean sendTestDigestEmail(String email, List<IpoEvent> ipoEvents);
}