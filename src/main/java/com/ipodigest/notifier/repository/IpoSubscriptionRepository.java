package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.IpoSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IpoSubscriptionRepository extends JpaRepository<IpoSubscription, Long> {
    
    List<IpoSubscription> findBySubscriberIdAndActiveTrue(Long subscriberId);
    
    List<IpoSubscription> findByIpoEventIdAndActiveTrue(Long ipoEventId);
    
    Optional<IpoSubscription> findBySubscriberIdAndIpoEventId(Long subscriberId, Long ipoEventId);
    
    @Query("SELECT s FROM IpoSubscription s WHERE s.active = true AND s.frequency = 'DAILY' " +
           "AND (s.lastNotificationSent IS NULL OR s.lastNotificationSent < :cutoffTime)")
    List<IpoSubscription> findSubscriptionsForDailyNotification(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    @Query("SELECT s.ipoEvent, COUNT(s) as subscriptionCount FROM IpoSubscription s " +
           "WHERE s.active = true GROUP BY s.ipoEvent ORDER BY subscriptionCount DESC")
    List<Object[]> findPopularIposBySubscriptionCount();
    
    long countByIpoEventIdAndActiveTrue(Long ipoEventId);
}