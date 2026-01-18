package com.healthflow.request.infrastructure.persistence;

import com.healthflow.request.domain.SlaTracking;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlaTrackingRepository extends JpaRepository<SlaTracking, UUID> {
  Optional<SlaTracking> findByHealthRequestId(UUID healthRequestId);
}
