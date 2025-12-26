package com.cabinet.backend.controller.Admin;

import com.cabinet.backend.dto.Admin.AdminDashboardDto;
import com.cabinet.backend.service.Admin.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AdminDashboardController {

    private final AdminDashboardService service;

    @GetMapping
    public AdminDashboardDto getDashboard() {
        return service.getDashboard();
    }
}
