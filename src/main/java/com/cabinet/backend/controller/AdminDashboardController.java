package com.cabinet.backend.controller;

import com.cabinet.backend.dto.AdminDashboardDto;
import com.cabinet.backend.service.AdminDashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminDashboardController {

    private final AdminDashboardService service;

    public AdminDashboardController(AdminDashboardService service) {
        this.service = service;
    }

    @GetMapping
    public AdminDashboardDto getDashboard() {
        return service.getDashboard();
    }
}