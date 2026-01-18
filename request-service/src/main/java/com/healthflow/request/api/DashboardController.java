package com.healthflow.request.api;

import com.healthflow.request.api.dto.dashboard.CountByPriorityDto;
import com.healthflow.request.api.dto.dashboard.CountByStatusDto;
import com.healthflow.request.api.dto.dashboard.CountByTypeDto;
import com.healthflow.request.api.dto.dashboard.DashboardSummaryDto;
import com.healthflow.request.application.DashboardService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  public DashboardSummaryDto getSummary() {
    return dashboardService.getSummary();
  }

  @GetMapping("/by-status")
  public List<CountByStatusDto> getByStatus() {
    return dashboardService.getCountByStatus();
  }

  @GetMapping("/by-type")
  public List<CountByTypeDto> getByType() {
    return dashboardService.getCountByType();
  }

  @GetMapping("/by-priority")
  public List<CountByPriorityDto> getByPriority() {
    return dashboardService.getCountByPriority();
  }
}
