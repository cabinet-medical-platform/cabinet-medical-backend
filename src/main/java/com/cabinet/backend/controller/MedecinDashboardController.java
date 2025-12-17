package com.cabinet.backend.controller;

import com.cabinet.backend.dto.*;
import com.cabinet.backend.service.MedecinDashboardService;
import com.cabinet.backend.service.impl.MedecinDashboardServiceImpl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@RestController
@RequestMapping("/api/medecin")
public class MedecinDashboardController {

    private final MedecinDashboardServiceImpl service;

    public MedecinDashboardController(MedecinDashboardService service) {
        this.service = (MedecinDashboardServiceImpl) service;
    }

    @GetMapping("/dashboard/stats")
    public MedecinStatsDTO stats() {
        return service.getStats();
    }

    @GetMapping("/rendez-vous/today")
    public List<RendezVousDTO> rendezVousToday() {
        return service.getRendezVousToday();
    }

    @GetMapping("/rendez-vous")
    public List<RendezVousDTO> rendezVousByDate(@RequestParam(value = "date", required = false) java.time.LocalDate date) {
        return service.getRendezVousByDate(date);
    }

    @GetMapping("/notifications")
    public List<NotificationDTO> notifications() {
        return service.getNotifications();
    }

    @GetMapping("/patients")
    public List<PatientDTO> patients() {
        return service.getPatients();
    }

    @GetMapping("/patients/search")
    public List<PatientDTO> search(@RequestParam("query") String query) {
        return service.searchPatients(query);
    }

    @GetMapping("/activite-mois")
    public ActiviteMoisDTO activiteMois() {
        return service.getActiviteMois();
    }

    @GetMapping("/profile")
    public ResponseEntity<MedecinProfileDTO> profile(@RequestParam(value = "medecinId", required = false) java.util.UUID medecinId) {
        MedecinProfileDTO dto = service.getProfile(medecinId);
        if (dto == null) return ResponseEntity.status(404).build();
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/notifications/{id}/lu")
    public ResponseEntity<NotificationDTO> markLu(@PathVariable("id") java.util.UUID id) {
        NotificationDTO dto = service.markNotificationLu(id);
        if (dto == null) return ResponseEntity.status(404).build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/notifications/{id}/examiner")
    public ResponseEntity<ConsultationStartDTO> examiner(@PathVariable("id") java.util.UUID id) {
        ConsultationStartDTO dto = service.examinerNotification(id);
        if (dto == null) return ResponseEntity.status(409).build();
        return ResponseEntity.status(201).body(dto);
    }
}
