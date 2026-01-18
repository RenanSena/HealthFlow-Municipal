package com.healthflow.request.application;

import com.healthflow.request.api.dto.dashboard.CountByPriorityDto;
import com.healthflow.request.api.dto.dashboard.CountByStatusDto;
import com.healthflow.request.api.dto.dashboard.CountByTypeDto;
import com.healthflow.request.api.dto.dashboard.DashboardSummaryDto;
import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.RequestType;
import com.healthflow.request.infrastructure.persistence.HealthRequestRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

  private final HealthRequestRepository healthRequestRepository;

  public DashboardService(HealthRequestRepository healthRequestRepository) {
    this.healthRequestRepository = healthRequestRepository;
  }

  public DashboardSummaryDto getSummary() {
    long totalOpen = healthRequestRepository.countByStatusNot(RequestStatus.COMPLETED);
    long totalBreached = healthRequestRepository.countBySlaBreachedTrue();
    long totalCritical = healthRequestRepository.countCritical();
    Double avgHours = healthRequestRepository.avgCompletionHoursLast30Days();
    double avgCompletionHours = avgHours != null ? avgHours : 0.0;
    double breachRate = totalOpen > 0 ? (double) totalBreached / totalOpen : 0.0;

    return new DashboardSummaryDto(
        totalOpen,
        totalBreached,
        totalCritical,
        avgCompletionHours,
        breachRate
    );
  }

  public List<CountByStatusDto> getCountByStatus() {
    return healthRequestRepository.countGroupByStatus().stream()
        .map(row -> new CountByStatusDto((RequestStatus) row[0], (Long) row[1]))
        .collect(Collectors.toList());
  }

  public List<CountByTypeDto> getCountByType() {
    return healthRequestRepository.countGroupByRequestType().stream()
        .map(row -> new CountByTypeDto((RequestType) row[0], (Long) row[1]))
        .collect(Collectors.toList());
  }

  public List<CountByPriorityDto> getCountByPriority() {
    return healthRequestRepository.countGroupByPriority().stream()
        .map(row -> new CountByPriorityDto((PriorityLevel) row[0], (Long) row[1]))
        .collect(Collectors.toList());
  }
}
