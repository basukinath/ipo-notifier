package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    

    List<EmailLog> findByDigestRunId(Long digestRunId);
    

    List<EmailLog> findBySubscriberIdOrderBySentAtDesc(Long subscriberId);
}