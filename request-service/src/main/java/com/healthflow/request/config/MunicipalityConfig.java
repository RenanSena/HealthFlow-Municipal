package com.healthflow.request.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "municipality")
public class MunicipalityConfig {

    private String name = "HealthFlow Municipal";
    private String legalDisclaimer = "";
    private String supportEmail = "";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLegalDisclaimer() {
        return legalDisclaimer;
    }

    public void setLegalDisclaimer(String legalDisclaimer) {
        this.legalDisclaimer = legalDisclaimer;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }
}
