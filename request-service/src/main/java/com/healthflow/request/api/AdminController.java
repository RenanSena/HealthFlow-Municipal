package com.healthflow.request.api;

import com.healthflow.request.pilot.PilotDemoDataSeeder;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Profile("pilot")
public class AdminController {

    private final PilotDemoDataSeeder demoDataSeeder;

    public AdminController(PilotDemoDataSeeder demoDataSeeder) {
        this.demoDataSeeder = demoDataSeeder;
    }

    @PostMapping("/demo/reset")
    @PreAuthorize("hasRole('CASE_MANAGER')")
    public ResponseEntity<String> resetDemoData() {
        demoDataSeeder.resetAndReseed();
        return ResponseEntity.ok("Demo data reset successfully");
    }
}
