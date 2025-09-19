package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.NotificationPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {
    
    List<NotificationPreference> findBySubscriberIdAndEnabledTrue(Long subscriberId);
    
    Optional<NotificationPreference> findBySubscriberIdAndChannelType(
            Long subscriberId, NotificationPreference.ChannelType channelType);
    
    List<NotificationPreference> findByChannelTypeAndEnabledTrueAndVerifiedTrue(
            NotificationPreference.ChannelType channelType);
}