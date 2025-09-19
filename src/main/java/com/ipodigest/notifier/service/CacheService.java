package com.ipodigest.notifier.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CacheService {
    
    @Cacheable(value = "ipoData", key = "#fromDate + '_' + #toDate")
    public <T> List<T> getCachedIpoData(LocalDate fromDate, LocalDate toDate, List<T> data) {
        return data;
    }
    
    @CacheEvict(value = "ipoData", allEntries = true)
    public void evictIpoDataCache() {
        // Cache eviction handled by annotation
    }
    
    @Cacheable(value = "subscriberStats", key = "'stats'")
    public <T> T getCachedSubscriberStats(T stats) {
        return stats;
    }
    
    @CacheEvict(value = "subscriberStats", allEntries = true)
    public void evictSubscriberStatsCache() {
        // Cache eviction handled by annotation
    }
    
    @Cacheable(value = "emailTemplates", key = "#templateName")
    public String getCachedEmailTemplate(String templateName, String template) {
        return template;
    }
}