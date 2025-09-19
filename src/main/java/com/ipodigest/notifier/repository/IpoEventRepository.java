package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.IpoEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IpoEventRepository extends JpaRepository<IpoEvent, Long> {
    

    Optional<IpoEvent> findByHashFingerprint(String hashFingerprint);
    

    @Query("SELECT i FROM IpoEvent i WHERE " +
           "(i.status = 'OPEN') OR " +
           "(i.status = 'UPCOMING' AND i.openDate BETWEEN :fromDate AND :toDate) " +
           "ORDER BY i.openDate ASC")
    List<IpoEvent> findAllActiveOrUpcomingInRange(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);
    

    List<IpoEvent> findByStatusOrderByOpenDateAsc(IpoEvent.IpoStatus status);
    

    List<IpoEvent> findByTypeOrderByOpenDateAsc(IpoEvent.IpoType type);
    

    List<IpoEvent> findByTypeAndStatusOrderByOpenDateAsc(IpoEvent.IpoType type, IpoEvent.IpoStatus status);
    

    List<IpoEvent> findByStatusAndFinalNotificationSentFalse(IpoEvent.IpoStatus status);
    

    List<IpoEvent> findByOpenDateBetweenOrderByOpenDateAsc(LocalDate startDate, LocalDate endDate);
}