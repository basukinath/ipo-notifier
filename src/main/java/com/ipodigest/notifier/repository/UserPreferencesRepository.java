package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.UserPreferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPreferencesRepository extends JpaRepository<UserPreferences, Long> {
    
    Optional<UserPreferences> findBySubscriberId(Long subscriberId);
    
    void deleteBySubscriberId(Long subscriberId);
}