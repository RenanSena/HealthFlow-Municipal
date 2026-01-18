package com.healthflow.request.api;

import com.healthflow.request.config.MunicipalityConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/municipality")
public class MunicipalityController {

    private final MunicipalityConfig municipalityConfig;

    public MunicipalityController(MunicipalityConfig municipalityConfig) {
        this.municipalityConfig = municipalityConfig;
    }

    @GetMapping
    public MunicipalityResponse getMunicipality() {
        return new MunicipalityResponse(
            municipalityConfig.getName(),
            municipalityConfig.getLegalDisclaimer(),
            municipalityConfig.getSupportEmail()
        );
    }

    public record MunicipalityResponse(
        String name,
        String legalDisclaimer,
        String supportEmail
    ) {}
}
