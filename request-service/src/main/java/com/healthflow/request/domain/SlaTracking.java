package com.healthflow.request.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sla_tracking")
public class SlaTracking {

  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "health_request_id", nullable = false, unique = true)
  private HealthRequest healthRequest;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "sla_policy_id", nullable = false)
  private SlaPolicy slaPolicy;

  @Column(name = "due_at", nullable = false)
  private Instant dueAt;

  @Column(name = "breached", nullable = false)
  private boolean breached;

  @Column(name = "breached_at")
  private Instant breachedAt;

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public HealthRequest getHealthRequest() {
    return healthRequest;
  }

  public void setHealthRequest(HealthRequest healthRequest) {
    this.healthRequest = healthRequest;
  }

  public SlaPolicy getSlaPolicy() {
    return slaPolicy;
  }

  public void setSlaPolicy(SlaPolicy slaPolicy) {
    this.slaPolicy = slaPolicy;
  }

  public Instant getDueAt() {
    return dueAt;
  }

  public void setDueAt(Instant dueAt) {
    this.dueAt = dueAt;
  }

  public boolean isBreached() {
    return breached;
  }

  public void setBreached(boolean breached) {
    this.breached = breached;
  }

  public Instant getBreachedAt() {
    return breachedAt;
  }

  public void setBreachedAt(Instant breachedAt) {
    this.breachedAt = breachedAt;
  }
}
