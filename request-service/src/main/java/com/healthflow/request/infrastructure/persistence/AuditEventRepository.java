package com.healthflow.request.infrastructure.persistence;

import com.healthflow.request.domain.AuditEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {
    List<AuditEvent> findByHealthRequestIdOrderByCreatedAtAsc(UUID requestId);

    @Modifying
    @Query(value = "UPDATE audit_event SET created_at = :createdAt WHERE id = :id", nativeQuery = true)
    void updateCreatedAt(@Param("id") UUID id, @Param("createdAt") Instant createdAt);
}
