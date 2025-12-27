package com.cabinet.backend.controller;

import com.cabinet.backend.dto.DashboardSecretaireDTO;
import com.cabinet.backend.service.DashboardSecretaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secretaire/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class DashboardSecretaireController {

    private final DashboardSecretaireService dashboardSecretaireService;

    @GetMapping
    public DashboardSecretaireDTO loadDashboard() {
        return dashboardSecretaireService.loadDashboard();
    }
}
