package com.healthflow.request.infrastructure.persistence;

import com.healthflow.request.domain.Citizen;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitizenRepository extends JpaRepository<Citizen, UUID> {}
