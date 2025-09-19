package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.IpoPerformanceMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IpoPerformanceMetricsRepository extends JpaRepository<IpoPerformanceMetrics, Long> {
    
    List<IpoPerformanceMetrics> findByIpoId(Long ipoId);
    
    List<IpoPerformanceMetrics> findByListingDateBetween(LocalDate start, LocalDate end);
    
    List<IpoPerformanceMetrics> findByListingDateAfter(LocalDate date);
    
    List<IpoPerformanceMetrics> findTop10ByOrderByListingDateDesc();
    
    @Query("SELECT COUNT(m) FROM IpoPerformanceMetrics m WHERE m.firstDayClose > m.listingPrice")
    long countSuccessfulIpos();
    
    @Query("SELECT AVG((m.firstDayClose - m.listingPrice) / m.listingPrice * 100) FROM IpoPerformanceMetrics m WHERE m.listingPrice > 0")
    Double getAverageListingGains();
}