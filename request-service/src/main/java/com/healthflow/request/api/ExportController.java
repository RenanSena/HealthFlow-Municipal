package com.healthflow.request.api;

import com.healthflow.request.api.dto.AuditEventDto;
import com.healthflow.request.api.dto.HealthRequestDetailsDto;
import com.healthflow.request.api.dto.HealthRequestResponseDto;
import com.healthflow.request.api.dto.dashboard.CountByPriorityDto;
import com.healthflow.request.api.dto.dashboard.CountByStatusDto;
import com.healthflow.request.api.dto.dashboard.CountByTypeDto;
import com.healthflow.request.api.dto.dashboard.DashboardSummaryDto;
import com.healthflow.request.application.DashboardService;
import com.healthflow.request.application.HealthRequestService;
import com.healthflow.request.application.csv.CsvWriter;
import com.healthflow.request.application.pdf.CasePdfGenerator;
import com.healthflow.request.application.pdf.DashboardPdfGenerator;
import com.healthflow.request.domain.HealthRequest;
import com.healthflow.request.infrastructure.persistence.HealthRequestRepository;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {

  private static final DateTimeFormatter FILE_DATE_FORMAT = 
      DateTimeFormatter.ofPattern("yyyyMMdd-HHmm").withZone(ZoneId.systemDefault());

  private final DashboardService dashboardService;
  private final HealthRequestService healthRequestService;
  private final HealthRequestRepository healthRequestRepository;
  private final DashboardPdfGenerator pdfGenerator;
  private final CasePdfGenerator casePdfGenerator;

  public ExportController(DashboardService dashboardService,
      HealthRequestService healthRequestService,
      HealthRequestRepository healthRequestRepository,
      DashboardPdfGenerator pdfGenerator,
      CasePdfGenerator casePdfGenerator) {
    this.dashboardService = dashboardService;
    this.healthRequestService = healthRequestService;
    this.healthRequestRepository = healthRequestRepository;
    this.pdfGenerator = pdfGenerator;
    this.casePdfGenerator = casePdfGenerator;
  }

  @GetMapping(value = "/dashboard.csv", produces = "text/csv")
  public ResponseEntity<String> exportDashboardCsv() {
    Instant now = Instant.now();
    String filename = "dashboard-" + FILE_DATE_FORMAT.format(now) + ".csv";

    DashboardSummaryDto summary = dashboardService.getSummary();
    List<CountByStatusDto> byStatus = dashboardService.getCountByStatus();
    List<CountByTypeDto> byType = dashboardService.getCountByType();
    List<CountByPriorityDto> byPriority = dashboardService.getCountByPriority();

    StringBuilder csv = new StringBuilder();

    csv.append(CsvWriter.line("generatedAt", now.toString()));
    csv.append(CsvWriter.line("totalOpen", String.valueOf(summary.totalOpen())));
    csv.append(CsvWriter.line("totalBreached", String.valueOf(summary.totalBreached())));
    csv.append(CsvWriter.line("totalCritical", String.valueOf(summary.totalCritical())));
    csv.append(CsvWriter.line("avgCompletionHours", String.valueOf(summary.avgCompletionHours())));
    csv.append(CsvWriter.line("breachRate", String.valueOf(summary.breachRate())));
    csv.append("\n");

    csv.append(CsvWriter.line("status", "count"));
    for (CountByStatusDto item : byStatus) {
      csv.append(CsvWriter.line(item.status().name(), String.valueOf(item.count())));
    }
    csv.append("\n");

    csv.append(CsvWriter.line("requestType", "count"));
    for (CountByTypeDto item : byType) {
      csv.append(CsvWriter.line(item.requestType().name(), String.valueOf(item.count())));
    }
    csv.append("\n");

    csv.append(CsvWriter.line("priority", "count"));
    for (CountByPriorityDto item : byPriority) {
      csv.append(CsvWriter.line(item.priority().name(), String.valueOf(item.count())));
    }

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.parseMediaType("text/csv"))
        .body(csv.toString());
  }

  @GetMapping(value = "/out-of-sla.csv", produces = "text/csv")
  public ResponseEntity<String> exportOutOfSlaCsv() {
    Instant now = Instant.now();
    String filename = "out-of-sla-" + FILE_DATE_FORMAT.format(now) + ".csv";

    List<HealthRequest> breached = healthRequestRepository.findBySlaBreachedTrueOrderByDueAtAsc();

    StringBuilder csv = new StringBuilder();

    csv.append(CsvWriter.line("generatedAt", now.toString()));
    csv.append("\n");

    csv.append(CsvWriter.line("id", "citizenId", "requestType", "priority", "status", "channel", "createdAt", "dueAt", "slaBreached"));
    for (HealthRequest req : breached) {
      csv.append(CsvWriter.line(
          req.getId().toString(),
          req.getCitizen().getId().toString(),
          req.getRequestType().name(),
          req.getPriority().name(),
          req.getStatus().name(),
          req.getChannel().name(),
          req.getCreatedAt() != null ? req.getCreatedAt().toString() : "",
          req.getDueAt() != null ? req.getDueAt().toString() : "",
          String.valueOf(req.isSlaBreached())
      ));
    }

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.parseMediaType("text/csv"))
        .body(csv.toString());
  }

  @GetMapping(value = "/dashboard.pdf", produces = "application/pdf")
  public ResponseEntity<byte[]> exportDashboardPdf(Authentication authentication) {
    Instant now = Instant.now();
    String filename = "dashboard-" + FILE_DATE_FORMAT.format(now) + ".pdf";

    DashboardSummaryDto summary = dashboardService.getSummary();
    List<CountByStatusDto> byStatus = dashboardService.getCountByStatus();
    List<CountByTypeDto> byType = dashboardService.getCountByType();
    List<CountByPriorityDto> byPriority = dashboardService.getCountByPriority();

    List<HealthRequest> breachedAll = healthRequestRepository.findBySlaBreachedTrueOrderByDueAtAsc();
    List<HealthRequestResponseDto> outOfSlaTop = breachedAll.stream()
        .limit(20)
        .map(this::mapToDto)
        .collect(Collectors.toList());

    String generatedBy = resolveUsername(authentication);

    byte[] pdfBytes = pdfGenerator.generate(summary, byStatus, byType, byPriority, outOfSlaTop, generatedBy, now);

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdfBytes);
  }

  private String resolveUsername(Authentication authentication) {
    if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
      String username = jwt.getClaimAsString("preferred_username");
      if (username != null && !username.isBlank()) {
        return username;
      }
      return jwt.getSubject();
    }
    return "unknown";
  }

  private HealthRequestResponseDto mapToDto(HealthRequest req) {
    return new HealthRequestResponseDto(
        req.getId(),
        req.getCitizen().getId(),
        req.getRequestType(),
        req.getPriority(),
        req.getStatus(),
        req.getChannel(),
        req.getCreatedAt(),
        req.getDueAt(),
        req.isSlaBreached()
    );
  }

  @GetMapping(value = "/requests/{id}.pdf", produces = "application/pdf")
  public ResponseEntity<byte[]> exportCasePdf(@PathVariable UUID id, Authentication authentication) {
    Instant now = Instant.now();
    String filename = "case-" + id.toString().substring(0, 8) + "-" + FILE_DATE_FORMAT.format(now) + ".pdf";

    HealthRequestDetailsDto details = healthRequestService.getDetailsById(id);
    String generatedBy = resolveUsername(authentication);

    byte[] pdfBytes = casePdfGenerator.generate(details, generatedBy, now);

    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.APPLICATION_PDF)
        .body(pdfBytes);
  }
}
