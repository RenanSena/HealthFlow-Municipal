package com.healthflow.request.api;

import com.healthflow.request.api.dto.CreateHealthRequestDto;
import com.healthflow.request.api.dto.HealthRequestDetailsDto;
import com.healthflow.request.api.dto.HealthRequestResponseDto;
import com.healthflow.request.api.dto.HealthRequestSearchCriteria;
import com.healthflow.request.application.HealthRequestService;
import com.healthflow.request.domain.PriorityLevel;
import com.healthflow.request.domain.RequestChannel;
import com.healthflow.request.domain.RequestStatus;
import com.healthflow.request.domain.RequestType;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/requests")
public class HealthRequestController {

  private final HealthRequestService service;

  public HealthRequestController(HealthRequestService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public HealthRequestResponseDto create(
      @Valid @RequestBody CreateHealthRequestDto dto,
      Authentication authentication) {
    return service.create(dto, authentication);
  }

  @GetMapping("/{id}")
  public HealthRequestResponseDto getById(@PathVariable UUID id) {
    return service.getById(id);
  }

  @GetMapping("/{id}/details")
  public HealthRequestDetailsDto getDetails(@PathVariable UUID id) {
    return service.getDetailsById(id);
  }

  @GetMapping
  public Page<HealthRequestResponseDto> search(
      @RequestParam(required = false) RequestStatus status,
      @RequestParam(required = false) PriorityLevel priority,
      @RequestParam(required = false) RequestType requestType,
      @RequestParam(required = false) RequestChannel channel,
      @RequestParam(required = false) Instant createdFrom,
      @RequestParam(required = false) Instant createdTo,
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

    HealthRequestSearchCriteria criteria = new HealthRequestSearchCriteria(
        status, priority, requestType, channel, createdFrom, createdTo);
    return service.search(criteria, pageable);
  }

  @GetMapping("/out-of-sla")
  public Page<HealthRequestResponseDto> outOfSla(
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
    return service.findOutOfSla(pageable);
  }

  @GetMapping("/critical")
  public Page<HealthRequestResponseDto> critical(
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
    return service.findCritical(pageable);
  }

  @PatchMapping("/{id}/complete")
  public HealthRequestResponseDto complete(@PathVariable UUID id, Authentication authentication) {
    return service.complete(id, authentication);
  }
}
