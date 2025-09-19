package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.Subscriber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {
    

    Optional<Subscriber> findByEmail(String email);
    

    Optional<Subscriber> findByVerificationToken(String verificationToken);
    

    Optional<Subscriber> findByUnsubscribeToken(String unsubscribeToken);
    

    @Query("SELECT s FROM Subscriber s WHERE s.verified = true AND s.unsubscribed = false")
    List<Subscriber> findAllActiveSubscribers();
    

    boolean existsByEmail(String email);
    
    long countByVerifiedTrue();
    
    @Query("SELECT COUNT(s) FROM Subscriber s WHERE s.unsubscribed = true AND s.updatedAt >= :date")
    long countUnsubscribesAfter(@Param("date") LocalDateTime date);
    
    @Query("SELECT COUNT(s) FROM Subscriber s WHERE s.verified = true AND s.unsubscribed = false AND s.createdAt <= :date")
    long countActiveSubscribersAt(@Param("date") LocalDateTime date);
    
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    long countByCreatedAtBefore(LocalDateTime date);
    
    @Query("SELECT COUNT(s) FROM Subscriber s WHERE s.unsubscribed = true AND s.updatedAt BETWEEN :start AND :end")
    long countUnsubscribesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}