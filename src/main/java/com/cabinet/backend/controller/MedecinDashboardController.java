package com.cabinet.backend.controller;

import com.cabinet.backend.dto.*;
import com.cabinet.backend.service.MedecinDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/medecin")
public class MedecinDashboardController {

    private final MedecinDashboardService service;

    public MedecinDashboardController(MedecinDashboardService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('MEDECIN')")
    @GetMapping("/dashboard/stats")
    public MedecinStatsDTO stats() {
        return service.getStats();
    }

    @PreAuthorize("hasRole('MEDECIN')")
    @GetMapping("/rendez-vous/today")
    public List<RendezVousDTO> rendezVousToday() {
        return service.getRendezVousToday();
    }

    @PreAuthorize("hasRole('MEDECIN')")
    @GetMapping("/notifications")
    public List<NotificationDTO> notifications() {
        return service.getNotifications();
    }

    @PreAuthorize("hasRole('MEDECIN')")
    @GetMapping("/patients")
    public List<PatientDTO> patients() {
        return service.getPatients();
    }

    @PreAuthorize("hasRole('MEDECIN')")
    @GetMapping("/patients/search")
    public List<PatientDTO> search(@RequestParam("query") String query) {
        return service.searchPatients(query);
    }

    @PreAuthorize("hasRole('MEDECIN')")
    @GetMapping("/activite-mois")
    public ActiviteMoisDTO activiteMois() {
        return service.getActiviteMois();
    }
}
