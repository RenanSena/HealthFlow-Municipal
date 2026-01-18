package com.healthflow.request.infrastructure.persistence;

import com.healthflow.request.domain.RequestType;
import com.healthflow.request.domain.SlaPolicy;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, UUID> {
  Optional<SlaPolicy> findByRequestTypeAndActiveTrue(RequestType requestType);
}
