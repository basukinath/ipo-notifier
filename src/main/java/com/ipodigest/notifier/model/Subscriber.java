package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "subscribers", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email", name = "uk_subscriber_email")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscriber {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "email", nullable = false)
    private String email;
    
    @Column(name = "verified", nullable = false)
    private Boolean verified;
    
    @Column(name = "verification_token")
    private String verificationToken;
    
    @Column(name = "verification_token_expiry")
    private LocalDateTime verificationTokenExpiry;
    
    @Column(name = "unsubscribed", nullable = false)
    private Boolean unsubscribed;
    
    @Column(name = "unsubscribe_token")
    private String unsubscribeToken;
    
    @Column(name = "preferences_json", columnDefinition = "TEXT")
    private String preferencesJson;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}