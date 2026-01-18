package com.healthflow.request.application;

import com.healthflow.request.domain.ActorType;
import com.healthflow.request.domain.AuditEvent;
import com.healthflow.request.domain.AuditEventType;
import com.healthflow.request.domain.HealthRequest;
import com.healthflow.request.domain.SlaTracking;
import com.healthflow.request.infrastructure.persistence.AuditEventRepository;
import com.healthflow.request.infrastructure.persistence.HealthRequestRepository;
import com.healthflow.request.infrastructure.persistence.SlaTrackingRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SlaBreachScheduler {

  private static final Logger log = LoggerFactory.getLogger(SlaBreachScheduler.class);

  private final HealthRequestRepository healthRequestRepository;
  private final SlaTrackingRepository slaTrackingRepository;
  private final AuditEventRepository auditEventRepository;

  public SlaBreachScheduler(
      HealthRequestRepository healthRequestRepository,
      SlaTrackingRepository slaTrackingRepository,
      AuditEventRepository auditEventRepository) {
    this.healthRequestRepository = healthRequestRepository;
    this.slaTrackingRepository = slaTrackingRepository;
    this.auditEventRepository = auditEventRepository;
  }

  @Scheduled(fixedDelay = 60000)
  @Transactional
  public void checkSlaBreaches() {
    Instant now = Instant.now();
    List<HealthRequest> breachedRequests = healthRequestRepository
        .findBySlaBreachedFalseAndDueAtBefore(now);

    if (!breachedRequests.isEmpty()) {
      log.info("Found {} requests with SLA breach", breachedRequests.size());
    }

    for (HealthRequest request : breachedRequests) {
      request.setSlaBreached(true);
      healthRequestRepository.save(request);

      slaTrackingRepository.findByHealthRequestId(request.getId())
          .ifPresent(tracking -> {
            tracking.setBreached(true);
            tracking.setBreachedAt(now);
            slaTrackingRepository.save(tracking);
          });

      AuditEvent evt = new AuditEvent();
      evt.setId(UUID.randomUUID());
      evt.setHealthRequest(request);
      evt.setEventType(AuditEventType.SLA_BREACHED);
      evt.setActorType(ActorType.SYSTEM);
      evt.setActorId("SYSTEM");
      evt.setPayloadJson("{\"breachedAt\":\"" + now + "\"}");
      auditEventRepository.save(evt);

      log.info("Marked request {} as SLA breached", request.getId());
    }
  }
}
