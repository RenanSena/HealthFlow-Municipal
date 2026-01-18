package com.healthflow.request.infrastructure.persistence;

import com.healthflow.request.api.dto.HealthRequestSearchCriteria;
import com.healthflow.request.domain.HealthRequest;
import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestChannel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.RequestType;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class HealthRequestSpecifications {

  private HealthRequestSpecifications() {}

  public static Specification<HealthRequest> withStatus(RequestStatus status) {
    return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
  }

  public static Specification<HealthRequest> withPriority(PriorityLevel priority) {
    return (root, query, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority);
  }

  public static Specification<HealthRequest> withRequestType(RequestType requestType) {
    return (root, query, cb) -> requestType == null ? null : cb.equal(root.get("requestType"), requestType);
  }

  public static Specification<HealthRequest> withChannel(RequestChannel channel) {
    return (root, query, cb) -> channel == null ? null : cb.equal(root.get("channel"), channel);
  }

  public static Specification<HealthRequest> createdAfter(Instant createdFrom) {
    return (root, query, cb) -> createdFrom == null ? null : cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom);
  }

  public static Specification<HealthRequest> createdBefore(Instant createdTo) {
    return (root, query, cb) -> createdTo == null ? null : cb.lessThanOrEqualTo(root.get("createdAt"), createdTo);
  }

  public static Specification<HealthRequest> fromCriteria(HealthRequestSearchCriteria criteria) {
    Specification<HealthRequest> spec = (root, query, cb) -> cb.conjunction();
    
    if (criteria.status() != null) {
      spec = spec.and(withStatus(criteria.status()));
    }
    if (criteria.priority() != null) {
      spec = spec.and(withPriority(criteria.priority()));
    }
    if (criteria.requestType() != null) {
      spec = spec.and(withRequestType(criteria.requestType()));
    }
    if (criteria.channel() != null) {
      spec = spec.and(withChannel(criteria.channel()));
    }
    if (criteria.createdFrom() != null) {
      spec = spec.and(createdAfter(criteria.createdFrom()));
    }
    if (criteria.createdTo() != null) {
      spec = spec.and(createdBefore(criteria.createdTo()));
    }
    
    return spec;
  }

  public static Specification<HealthRequest> critical() {
    return (root, query, cb) -> cb.or(
        root.get("priority").in(List.of(PriorityLevel.HIGH, PriorityLevel.CRITICAL)),
        cb.isTrue(root.get("slaBreached"))
    );
  }
}
