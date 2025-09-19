package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.model.DigestRun;
import com.ipodigest.notifier.model.EmailLog;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.EmailLogRepository;
import com.ipodigest.notifier.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    
    private final JavaMailSender emailSender;
    private final TemplateEngine templateEngine;
    private final EmailLogRepository emailLogRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${app.verification.url}")
    private String verificationBaseUrl;
    
    @Value("${app.unsubscribe.url}")
    private String unsubscribeBaseUrl;

    @Override
    public boolean sendVerificationEmail(Subscriber subscriber) {
        try {
            Context context = new Context();
            context.setVariable("email", subscriber.getEmail());
            context.setVariable("verificationUrl", 
                    verificationBaseUrl + "?token=" + subscriber.getVerificationToken());
            
            String htmlContent = templateEngine.process("email/verification-email", context);
            
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(subscriber.getEmail());
            helper.setSubject("IPO Digest - Verify Your Email");
            helper.setText(htmlContent, true);
            
            emailSender.send(message);
            log.info("Sent verification email to: {}", subscriber.getEmail());
            return true;
        } catch (MessagingException e) {
            log.error("Failed to send verification email to: {}", subscriber.getEmail(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean sendDigestEmail(Subscriber subscriber, List<IpoEvent> ipoEvents, DigestRun digestRun) {
        try {
            String subject = "IPO Digest: Upcoming/Open IPOs for " + 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            
            String htmlContent = generateDigestEmailContent(subscriber, ipoEvents);
            
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(subscriber.getEmail());
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            emailSender.send(message);
            log.info("Sent digest email to: {}", subscriber.getEmail());
            
            // Log the email send
            EmailLog emailLog = EmailLog.builder()
                    .digestRun(digestRun)
                    .subscriber(subscriber)
                    .email(subscriber.getEmail())
                    .subject(subject)
                    .status(EmailLog.EmailStatus.SENT)
                    .build();
            emailLogRepository.save(emailLog);
            
            return true;
        } catch (MessagingException e) {
            log.error("Failed to send digest email to: {}", subscriber.getEmail(), e);
            
            // Log the failure
            EmailLog emailLog = EmailLog.builder()
                    .digestRun(digestRun)
                    .subscriber(subscriber)
                    .email(subscriber.getEmail())
                    .subject("IPO Digest: Upcoming/Open IPOs")
                    .status(EmailLog.EmailStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .build();
            emailLogRepository.save(emailLog);
            
            return false;
        }
    }
    
    @Override
    public String generateDigestEmailContent(List<IpoEvent> ipoEvents) {
        Context context = new Context();
        context.setVariable("ipoEvents", ipoEvents);
        context.setVariable("currentDate", 
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        
        // Generate content without subscriber-specific data (for preview/test purposes)
        return templateEngine.process("email/digest-email", context);
    }
    
    private String generateDigestEmailContent(Subscriber subscriber, List<IpoEvent> ipoEvents) {
        Context context = new Context();
        context.setVariable("ipoEvents", ipoEvents);
        context.setVariable("currentDate", 
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        context.setVariable("subscriberEmail", subscriber.getEmail());
        context.setVariable("unsubscribeUrl", 
                unsubscribeBaseUrl + "?token=" + subscriber.getUnsubscribeToken());
        
        return templateEngine.process("email/digest-email", context);
    }

    @Override
    public boolean sendTestDigestEmail(String email, List<IpoEvent> ipoEvents) {
        try {
            String subject = "IPO Digest: Test Email - Upcoming/Open IPOs for " +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            
            Context context = new Context();
            context.setVariable("ipoEvents", ipoEvents);
            context.setVariable("currentDate", 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
            context.setVariable("subscriberEmail", email);
            context.setVariable("unsubscribeUrl", "#"); // No unsubscribe link for test emails
            
            String htmlContent = templateEngine.process("email/digest-email", context);
            
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(email);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            emailSender.send(message);
            log.info("Sent test digest email to: {}", email);
            return true;
        } catch (MessagingException e) {
            log.error("Failed to send test digest email to: {}", email, e);
            return false;
        }
    }
}