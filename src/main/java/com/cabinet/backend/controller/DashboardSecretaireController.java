package com.cabinet.backend.controller;

import com.cabinet.backend.dto.DashboardSecretaireResponse;
import com.cabinet.backend.service.DashboardSecretaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/secretaire")
@RequiredArgsConstructor
@CrossOrigin
public class DashboardSecretaireController {

    private final DashboardSecretaireService dashboardSecretaireService;

    @GetMapping("/dashboard")
    public DashboardSecretaireResponse getDashboard() {
        return dashboardSecretaireService.getDashboardSecretaire();
    }
}
