package com.healthflow.request.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthflow.request.api.dto.AuditEventDto;
import com.healthflow.request.api.dto.CitizenResponseDto;
import com.healthflow.request.api.dto.CreateHealthRequestDto;
import com.healthflow.request.api.dto.HealthRequestDetailsDto;
import com.healthflow.request.api.dto.HealthRequestResponseDto;
import com.healthflow.request.api.dto.HealthRequestSearchCriteria;
import com.healthflow.request.domain.ActorType;
import com.healthflow.request.domain.AuditEvent;
import com.healthflow.request.domain.AuditEventType;
import com.healthflow.request.domain.Citizen;
import com.healthflow.request.domain.HealthRequest;
import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.SlaPolicy;
import com.healthflow.request.domain.SlaTracking;
import com.healthflow.request.infrastructure.persistence.AuditEventRepository;
import com.healthflow.request.infrastructure.persistence.CitizenRepository;
import com.healthflow.request.infrastructure.persistence.HealthRequestRepository;
import com.healthflow.request.infrastructure.persistence.HealthRequestSpecifications;
import com.healthflow.request.infrastructure.persistence.SlaPolicyRepository;
import com.healthflow.request.infrastructure.persistence.SlaTrackingRepository;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class HealthRequestService {

  private final CitizenRepository citizenRepository;
  private final HealthRequestRepository requestRepository;
  private final AuditEventRepository auditEventRepository;
  private final SlaPolicyRepository slaPolicyRepository;
  private final SlaTrackingRepository slaTrackingRepository;
  private final ObjectMapper objectMapper;

  public HealthRequestService(
      CitizenRepository citizenRepository,
      HealthRequestRepository requestRepository,
      AuditEventRepository auditEventRepository,
      SlaPolicyRepository slaPolicyRepository,
      SlaTrackingRepository slaTrackingRepository,
      ObjectMapper objectMapper) {
    this.citizenRepository = citizenRepository;
    this.requestRepository = requestRepository;
    this.auditEventRepository = auditEventRepository;
    this.slaPolicyRepository = slaPolicyRepository;
    this.slaTrackingRepository = slaTrackingRepository;
    this.objectMapper = objectMapper;
  }

  @Transactional
  public HealthRequestResponseDto create(CreateHealthRequestDto dto, Authentication authentication) {
    Citizen citizen = new Citizen();
    citizen.setId(UUID.randomUUID());
    citizen.setFullName(dto.citizen().fullName());
    citizen.setBirthDate(dto.citizen().birthDate());
    citizen.setPhone(dto.citizen().phone());
    citizen.setEmail(dto.citizen().email());
    citizen.setAddress(dto.citizen().address());
    citizenRepository.save(citizen);

    HealthRequest request = new HealthRequest();
    request.setId(UUID.randomUUID());
    request.setCitizen(citizen);
    request.setRequestType(dto.requestType());
    request.setChannel(dto.channel());
    request.setDescription(dto.description());
    request.setStatus(RequestStatus.RECEIVED);
    request.setPriority(PriorityLevel.MEDIUM);
    request.setSlaBreached(false);

    HealthRequest saved = requestRepository.save(request);

    writeAuditEvent(saved, AuditEventType.REQUEST_CREATED, dto, authentication);

    SlaPolicy policy = slaPolicyRepository.findByRequestTypeAndActiveTrue(dto.requestType())
        .orElse(null);

    if (policy != null) {
      Instant dueAt = saved.getCreatedAt().plus(policy.getDurationHours(), ChronoUnit.HOURS);

      saved.setDueAt(dueAt);
      saved = requestRepository.save(saved);

      SlaTracking tracking = new SlaTracking();
      tracking.setId(UUID.randomUUID());
      tracking.setHealthRequest(saved);
      tracking.setSlaPolicy(policy);
      tracking.setDueAt(dueAt);
      tracking.setBreached(false);
      slaTrackingRepository.save(tracking);

      writeAuditEvent(saved, AuditEventType.SLA_DEFINED,
          Map.of("dueAt", dueAt.toString(), "durationHours", policy.getDurationHours()),
          authentication);
    }

    return map(saved);
  }

  public HealthRequestResponseDto getById(UUID id) {
    HealthRequest request = requestRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("HealthRequest not found: " + id));
    return map(request);
  }

  public HealthRequestDetailsDto getDetailsById(UUID id) {
    HealthRequest request = requestRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("HealthRequest not found: " + id));
    
    List<AuditEvent> auditEvents = auditEventRepository.findByHealthRequestIdOrderByCreatedAtAsc(id);
    
    return new HealthRequestDetailsDto(
        map(request),
        mapCitizen(request.getCitizen()),
        auditEvents.stream().map(this::mapAuditEvent).toList()
    );
  }

  @Transactional
  public Page<HealthRequestResponseDto> search(HealthRequestSearchCriteria criteria, Pageable pageable) {
    var spec = HealthRequestSpecifications.fromCriteria(criteria);
    return requestRepository.findAll(spec, pageable).map(this::map);
  }

  public Page<HealthRequestResponseDto> findOutOfSla(Pageable pageable) {
    return requestRepository.findBySlaBreachedTrue(pageable).map(this::map);
  }

  public Page<HealthRequestResponseDto> findCritical(Pageable pageable) {
    var spec = HealthRequestSpecifications.critical();
    return requestRepository.findAll(spec, pageable).map(this::map);
  }

  @Transactional
  public HealthRequestResponseDto complete(UUID id, Authentication authentication) {
    HealthRequest request = requestRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("HealthRequest not found: " + id));

    request.setStatus(RequestStatus.COMPLETED);
    request.setCompletedAt(java.time.Instant.now());
    HealthRequest saved = requestRepository.save(request);

    writeAuditEvent(saved, AuditEventType.REQUEST_COMPLETED, 
        Map.of("completedAt", saved.getCompletedAt().toString()), authentication);

    return map(saved);
  }

  private void writeAuditEvent(HealthRequest request, AuditEventType type, Object payload, Authentication authentication) {
    AuditActor actor = resolveActor(authentication);
    AuditEvent evt = new AuditEvent();
    evt.setId(UUID.randomUUID());
    evt.setHealthRequest(request);
    evt.setEventType(type);
    evt.setActorType(actor.actorType());
    evt.setActorId(actor.actorId());
    evt.setActorUsername(actor.actorUsername());
    evt.setPayloadJson(toJson(payload));
    auditEventRepository.save(evt);
  }

  private String toJson(Object payload) {
    try {
      return objectMapper.writeValueAsString(payload);
    } catch (Exception e) {
      return "{\"serializationError\":true}";
    }
  }

  private AuditActor resolveActor(Authentication authentication) {
    if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
      String sub = jwt.getSubject();
      String username = jwt.getClaimAsString("preferred_username");
      return new AuditActor(ActorType.USER, sub, username);
    }
    return new AuditActor(ActorType.SYSTEM, "SYSTEM", null);
  }

  private HealthRequestResponseDto map(HealthRequest request) {
    return new HealthRequestResponseDto(
        request.getId(),
        request.getCitizen().getId(),
        request.getRequestType(),
        request.getPriority(),
        request.getStatus(),
        request.getChannel(),
        request.getCreatedAt(),
        request.getDueAt(),
        request.isSlaBreached());
  }

  private CitizenResponseDto mapCitizen(Citizen citizen) {
    return new CitizenResponseDto(
        citizen.getId(),
        citizen.getFullName(),
        citizen.getNationalId(),
        citizen.getBirthDate(),
        citizen.getPhone(),
        citizen.getEmail(),
        citizen.getAddress()
    );
  }

  private AuditEventDto mapAuditEvent(AuditEvent event) {
    return new AuditEventDto(
        event.getId(),
        event.getEventType(),
        event.getActorType(),
        event.getActorUsername(),
        event.getActorId(),
        event.getPayloadJson(),
        event.getCreatedAt()
    );
  }

  private record AuditActor(ActorType actorType, String actorId, String actorUsername) {}
}
