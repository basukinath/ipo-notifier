package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.DigestRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface DigestRunRepository extends JpaRepository<DigestRun, Long> {
    

    Optional<DigestRun> findByRunDate(LocalDate runDate);
    

    Optional<DigestRun> findFirstByStatusOrderByRunDateDesc(DigestRun.DigestStatus status);
}