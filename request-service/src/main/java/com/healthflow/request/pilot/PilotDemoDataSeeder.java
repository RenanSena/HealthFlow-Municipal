package com.healthflow.request.pilot;

import com.healthflow.request.domain.ActorType;
import com.healthflow.request.domain.AuditEvent;
import com.healthflow.request.domain.AuditEventType;
import com.healthflow.request.domain.Citizen;
import com.healthflow.request.domain.HealthRequest;
import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestChannel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.RequestType;
import com.healthflow.request.domain.SlaPolicy;
import com.healthflow.request.domain.SlaTracking;
import com.healthflow.request.infrastructure.persistence.AuditEventRepository;
import com.healthflow.request.infrastructure.persistence.CitizenRepository;
import com.healthflow.request.infrastructure.persistence.HealthRequestRepository;
import com.healthflow.request.infrastructure.persistence.SlaPolicyRepository;
import com.healthflow.request.infrastructure.persistence.SlaTrackingRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("pilot")
public class PilotDemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PilotDemoDataSeeder.class);

    private static final String SEED_ACTOR_ID = "PILOT-SEED";
    private static final String SEED_ACTOR_USERNAME = "manager1";

    @Value("${pilot.seed-demo-data:false}")
    private boolean seedDemoData;

    private final HealthRequestRepository healthRequestRepository;
    private final CitizenRepository citizenRepository;
    private final AuditEventRepository auditEventRepository;
    private final SlaPolicyRepository slaPolicyRepository;
    private final SlaTrackingRepository slaTrackingRepository;
    private final EntityManager entityManager;

    public PilotDemoDataSeeder(
            HealthRequestRepository healthRequestRepository,
            CitizenRepository citizenRepository,
            AuditEventRepository auditEventRepository,
            SlaPolicyRepository slaPolicyRepository,
            SlaTrackingRepository slaTrackingRepository,
            EntityManager entityManager) {
        this.healthRequestRepository = healthRequestRepository;
        this.citizenRepository = citizenRepository;
        this.auditEventRepository = auditEventRepository;
        this.slaPolicyRepository = slaPolicyRepository;
        this.slaTrackingRepository = slaTrackingRepository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seedDemoData) {
            log.info("Pilot demo data seeding is disabled");
            return;
        }

        if (healthRequestRepository.count() > 0) {
            log.info("Database already has data, skipping demo seed");
            return;
        }

        log.info(">>> Starting Pilot Demo Data Seed <<<");
        seedDemoData();
        log.info(">>> Pilot Demo Data Seed Complete <<<");
    }

    public void seedDemoData() {
        Instant now = Instant.now();

        // 5 Normal requests (RECEIVED, MEDIUM priority, SLA ok)
        createNormalRequest("Maria Santos", "maria.santos@email.pt", "912345678", 
            RequestType.SNS_REFERRAL, RequestChannel.WEB, now.minus(1, ChronoUnit.HOURS));
        createNormalRequest("João Silva", "joao.silva@email.pt", "913456789",
            RequestType.IPSS_SUPPORT, RequestChannel.PHONE, now.minus(3, ChronoUnit.HOURS));
        createNormalRequest("Ana Ferreira", "ana.ferreira@email.pt", "914567890",
            RequestType.TRANSPORT_NON_URGENT, RequestChannel.PAPER, now.minus(5, ChronoUnit.HOURS));
        createNormalRequest("Pedro Costa", "pedro.costa@email.pt", "915678901",
            RequestType.SNS_REFERRAL, RequestChannel.WEB, now.minus(8, ChronoUnit.HOURS));
        createNormalRequest("Sofia Oliveira", "sofia.oliveira@email.pt", "916789012",
            RequestType.IPSS_SUPPORT, RequestChannel.EMAIL, now.minus(12, ChronoUnit.HOURS));

        // 2 Critical requests (CRITICAL priority, RECEIVED, SLA ok)
        createCriticalRequest("Carlos Rodrigues", "carlos.rodrigues@email.pt", "917890123",
            RequestType.TRANSPORT_URGENT, RequestChannel.PHONE, now.minus(30, ChronoUnit.MINUTES));
        createCriticalRequest("Teresa Martins", "teresa.martins@email.pt", "918901234",
            RequestType.TRANSPORT_URGENT, RequestChannel.PHONE, now.minus(45, ChronoUnit.MINUTES));

        // 2 Completed requests (for avgCompletionHours > 0)
        // Note: completedAt must be AFTER createdAt for positive completion hours
        // Since createdAt is set by @PrePersist to "now", we set completedAt to "now" as well
        // The actual completion time calculation will use the DB values
        createCompletedRequest("Manuel Pereira", "manuel.pereira@email.pt", "919012345",
            RequestType.SNS_REFERRAL, RequestChannel.WEB, 24); // 24h completion time
        createCompletedRequest("Luísa Almeida", "luisa.almeida@email.pt", "910123456",
            RequestType.IPSS_SUPPORT, RequestChannel.PAPER, 8); // 8h completion time

        // 1 Breached request (slaBreached = true, dueAt in past)
        createBreachedRequest("António Sousa", "antonio.sousa@email.pt", "911234567",
            RequestType.SNS_REFERRAL, RequestChannel.WEB,
            now.minus(130, ChronoUnit.HOURS), now.minus(2, ChronoUnit.HOURS)); // Created 130h ago, due 2h ago
    }

    private void createNormalRequest(String name, String email, String phone,
            RequestType type, RequestChannel channel, Instant createdAt) {
        Citizen citizen = createCitizen(name, email, phone);
        HealthRequest request = createRequest(citizen, type, channel, PriorityLevel.MEDIUM, 
            RequestStatus.RECEIVED, createdAt, false, null);
        
        SlaPolicy policy = slaPolicyRepository.findByRequestTypeAndActiveTrue(type).orElse(null);
        Instant dueAt = policy != null 
            ? createdAt.plus(policy.getDurationHours(), ChronoUnit.HOURS)
            : createdAt.plus(120, ChronoUnit.HOURS);
        request.setDueAt(dueAt);
        healthRequestRepository.save(request);

        createSlaTracking(request, policy, dueAt, false);
        createAuditEvent(request, AuditEventType.REQUEST_CREATED, createdAt, 
            "{\"requestType\":\"" + type + "\",\"channel\":\"" + channel + "\"}");
        createAuditEvent(request, AuditEventType.SLA_DEFINED, createdAt.plus(1, ChronoUnit.SECONDS),
            "{\"dueAt\":\"" + dueAt + "\"}");
    }

    private void createCriticalRequest(String name, String email, String phone,
            RequestType type, RequestChannel channel, Instant createdAt) {
        Citizen citizen = createCitizen(name, email, phone);
        HealthRequest request = createRequest(citizen, type, channel, PriorityLevel.CRITICAL,
            RequestStatus.RECEIVED, createdAt, false, null);

        SlaPolicy policy = slaPolicyRepository.findByRequestTypeAndActiveTrue(type).orElse(null);
        Instant dueAt = policy != null
            ? createdAt.plus(policy.getDurationHours(), ChronoUnit.HOURS)
            : createdAt.plus(4, ChronoUnit.HOURS);
        request.setDueAt(dueAt);
        healthRequestRepository.save(request);

        createSlaTracking(request, policy, dueAt, false);
        createAuditEvent(request, AuditEventType.REQUEST_CREATED, createdAt,
            "{\"requestType\":\"" + type + "\",\"channel\":\"" + channel + "\",\"priority\":\"CRITICAL\"}");
        createAuditEvent(request, AuditEventType.SLA_DEFINED, createdAt.plus(1, ChronoUnit.SECONDS),
            "{\"dueAt\":\"" + dueAt + "\"}");
    }

    private void createCompletedRequest(String name, String email, String phone,
            RequestType type, RequestChannel channel, int completionHours) {
        Citizen citizen = createCitizen(name, email, phone);
        Instant now = Instant.now();
        // Set completedAt to be completionHours after now (which will be after createdAt set by @PrePersist)
        Instant completedAt = now.plus(completionHours, ChronoUnit.HOURS);
        
        HealthRequest request = createRequest(citizen, type, channel, PriorityLevel.MEDIUM,
            RequestStatus.COMPLETED, now, false, completedAt);

        SlaPolicy policy = slaPolicyRepository.findByRequestTypeAndActiveTrue(type).orElse(null);
        Instant dueAt = policy != null
            ? now.plus(policy.getDurationHours(), ChronoUnit.HOURS)
            : now.plus(120, ChronoUnit.HOURS);
        request.setDueAt(dueAt);
        healthRequestRepository.save(request);

        createSlaTracking(request, policy, dueAt, false);
        createAuditEvent(request, AuditEventType.REQUEST_CREATED, now,
            "{\"requestType\":\"" + type + "\",\"channel\":\"" + channel + "\"}");
        createAuditEvent(request, AuditEventType.SLA_DEFINED, now.plus(1, ChronoUnit.SECONDS),
            "{\"dueAt\":\"" + dueAt + "\"}");
        createAuditEvent(request, AuditEventType.REQUEST_COMPLETED, completedAt,
            "{\"completedAt\":\"" + completedAt + "\"}");
    }

    private void createBreachedRequest(String name, String email, String phone,
            RequestType type, RequestChannel channel, Instant createdAt, Instant dueAt) {
        Citizen citizen = createCitizen(name, email, phone);
        HealthRequest request = createRequest(citizen, type, channel, PriorityLevel.HIGH,
            RequestStatus.RECEIVED, createdAt, true, null);
        request.setDueAt(dueAt);
        healthRequestRepository.save(request);

        SlaPolicy policy = slaPolicyRepository.findByRequestTypeAndActiveTrue(type).orElse(null);
        createSlaTracking(request, policy, dueAt, true);

        createAuditEvent(request, AuditEventType.REQUEST_CREATED, createdAt,
            "{\"requestType\":\"" + type + "\",\"channel\":\"" + channel + "\"}");
        createAuditEvent(request, AuditEventType.SLA_DEFINED, createdAt.plus(1, ChronoUnit.SECONDS),
            "{\"dueAt\":\"" + dueAt + "\"}");
        createAuditEventSystem(request, AuditEventType.SLA_BREACHED, dueAt.plus(1, ChronoUnit.MINUTES),
            "{\"breachedAt\":\"" + dueAt + "\"}");
    }

    private Citizen createCitizen(String name, String email, String phone) {
        Citizen citizen = new Citizen();
        citizen.setId(UUID.randomUUID());
        citizen.setFullName(name);
        citizen.setEmail(email);
        citizen.setPhone(phone);
        citizen.setBirthDate(LocalDate.of(1970 + (int)(Math.random() * 40), 
            1 + (int)(Math.random() * 12), 1 + (int)(Math.random() * 28)));
        citizen.setAddress("Rua " + name.split(" ")[1] + ", " + (int)(Math.random() * 200 + 1) + ", Leiria");
        return citizenRepository.save(citizen);
    }

    private HealthRequest createRequest(Citizen citizen, RequestType type, RequestChannel channel,
            PriorityLevel priority, RequestStatus status, Instant createdAt, 
            boolean slaBreached, Instant completedAt) {
        HealthRequest request = new HealthRequest();
        request.setId(UUID.randomUUID());
        request.setCitizen(citizen);
        request.setRequestType(type);
        request.setChannel(channel);
        request.setPriority(priority);
        request.setStatus(status);
        request.setSlaBreached(slaBreached);
        request.setCompletedAt(completedAt);
        request.setDescription("Demo request for " + citizen.getFullName());
        
        HealthRequest saved = healthRequestRepository.save(request);
        entityManager.flush();
        // Update createdAt via native query since it's auto-generated
        healthRequestRepository.updateCreatedAt(saved.getId(), createdAt);
        entityManager.flush();
        return saved;
    }

    private void createSlaTracking(HealthRequest request, SlaPolicy policy, Instant dueAt, boolean breached) {
        SlaTracking tracking = new SlaTracking();
        tracking.setId(UUID.randomUUID());
        tracking.setHealthRequest(request);
        tracking.setSlaPolicy(policy);
        tracking.setDueAt(dueAt);
        tracking.setBreached(breached);
        if (breached) {
            tracking.setBreachedAt(dueAt);
        }
        slaTrackingRepository.save(tracking);
    }

    private void createAuditEvent(HealthRequest request, AuditEventType type, Instant createdAt, String payload) {
        AuditEvent event = new AuditEvent();
        event.setId(UUID.randomUUID());
        event.setHealthRequest(request);
        event.setEventType(type);
        event.setActorType(ActorType.USER);
        event.setActorId(SEED_ACTOR_ID);
        event.setActorUsername(SEED_ACTOR_USERNAME);
        event.setPayloadJson(payload);
        AuditEvent saved = auditEventRepository.save(event);
        auditEventRepository.updateCreatedAt(saved.getId(), createdAt);
    }

    private void createAuditEventSystem(HealthRequest request, AuditEventType type, Instant createdAt, String payload) {
        AuditEvent event = new AuditEvent();
        event.setId(UUID.randomUUID());
        event.setHealthRequest(request);
        event.setEventType(type);
        event.setActorType(ActorType.SYSTEM);
        event.setActorId("SYSTEM");
        event.setActorUsername(null);
        event.setPayloadJson(payload);
        AuditEvent saved = auditEventRepository.save(event);
        auditEventRepository.updateCreatedAt(saved.getId(), createdAt);
    }

    @Transactional
    public void resetAndReseed() {
        log.info(">>> Resetting demo data <<<");
        auditEventRepository.deleteAll();
        slaTrackingRepository.deleteAll();
        healthRequestRepository.deleteAll();
        citizenRepository.deleteAll();
        log.info(">>> All data deleted, reseeding <<<");
        seedDemoData();
        log.info(">>> Demo data reset complete <<<");
    }
}
