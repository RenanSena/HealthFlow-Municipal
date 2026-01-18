package com.healthflow.request.infrastructure.persistence;

import com.healthflow.request.domain.HealthRequest;
import com.healthflow.request.domain.RequestStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HealthRequestRepository extends JpaRepository<HealthRequest, UUID>, JpaSpecificationExecutor<HealthRequest> {
  List<HealthRequest> findBySlaBreachedFalseAndDueAtBefore(Instant now);
  Page<HealthRequest> findBySlaBreachedTrue(Pageable pageable);
  List<HealthRequest> findBySlaBreachedTrueOrderByDueAtAsc();

  long countByStatusNot(RequestStatus status);
  long countBySlaBreachedTrue();

  @Query("SELECT COUNT(h) FROM HealthRequest h WHERE h.priority IN (com.healthflow.request.domain.PriorityLevel.HIGH, com.healthflow.request.domain.PriorityLevel.CRITICAL) OR h.slaBreached = true")
  long countCritical();

  @Query("SELECT h.status, COUNT(h) FROM HealthRequest h GROUP BY h.status")
  List<Object[]> countGroupByStatus();

  @Query("SELECT h.requestType, COUNT(h) FROM HealthRequest h GROUP BY h.requestType")
  List<Object[]> countGroupByRequestType();

  @Query("SELECT h.priority, COUNT(h) FROM HealthRequest h GROUP BY h.priority")
  List<Object[]> countGroupByPriority();

  @Query(value = "SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (completed_at - created_at)) / 3600), 0) FROM health_request WHERE completed_at IS NOT NULL AND created_at >= NOW() - INTERVAL '30 days'", nativeQuery = true)
  Double avgCompletionHoursLast30Days();

  @Modifying
  @Query(value = "UPDATE health_request SET created_at = :createdAt WHERE id = :id", nativeQuery = true)
  void updateCreatedAt(@Param("id") UUID id, @Param("createdAt") Instant createdAt);
}
