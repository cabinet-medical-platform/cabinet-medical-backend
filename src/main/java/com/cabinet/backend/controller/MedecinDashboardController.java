package com.cabinet.backend.controller;

import com.cabinet.backend.dto.*;
import com.cabinet.backend.service.MedecinDashboardService;
import com.cabinet.backend.service.impl.MedecinDashboardServiceImpl;
import com.cabinet.backend.repository.MedecinRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@RestController
@RequestMapping("/api/medecin")
public class MedecinDashboardController {

    private final MedecinDashboardServiceImpl service;
    private final com.cabinet.backend.service.RendezVousService rendezVousService;
    private final com.cabinet.backend.service.PatientService patientService;
    private final com.cabinet.backend.service.DossierMedicalService dossierMedicalService;
    private final MedecinRepository medecinRepository;

    public MedecinDashboardController(MedecinDashboardService service,
                                      com.cabinet.backend.service.RendezVousService rendezVousService,
                                      com.cabinet.backend.service.PatientService patientService,
                                      com.cabinet.backend.service.DossierMedicalService dossierMedicalService,
                                      MedecinRepository medecinRepository) {
        this.service = (MedecinDashboardServiceImpl) service;
        this.rendezVousService = rendezVousService;
        this.patientService = patientService;
        this.dossierMedicalService = dossierMedicalService;
        this.medecinRepository = medecinRepository;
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
    public List<RendezVousDTO> getHistorique(
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate dateDebut,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate dateFin,
            @RequestParam(required = false) com.cabinet.backend.enums.StatutRdv statut,
            @RequestParam(value = "date", required = false) java.time.LocalDate date // Legacy support
    ) {
        if (date != null) {
            dateDebut = date;
            dateFin = date;
        }
        return rendezVousService.getHistoriqueRendezVous(dateDebut, dateFin, statut);
    }

    @GetMapping("/rendez-vous/stats")
    public RendezVousStatsMedecinDTO getRendezVousStats() {
        return rendezVousService.getRendezVousStats();
    }

    @GetMapping("/notifications")
    public List<NotificationDTO> notifications() {
        return service.getNotifications();
    }

    @GetMapping("/patients")
    public List<PatientDto> patients() {
        return patientService.getAllMedecin();
    }

    @GetMapping("/patients/search")
    public List<PatientDto> search(@RequestParam("query") String query) {
        return patientService.searchPatientsMedecin(query);
    }

    @GetMapping("/patients/stats")
    public PatientStatsMedecinDTO patientStats() {
        return patientService.getPatientStats();
    }

    @GetMapping("/dossiers-medicaux")
    public Page<com.cabinet.backend.dto.DossierMedicalListItemDTO> listDossiers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sort", defaultValue = "dernierVisite,DESC") String sort
    ) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return Page.empty();
        String email = authentication.getName();
        java.util.Optional<com.cabinet.backend.entity.Medecin> opt = medecinRepository.findByEmail(email);
        if (opt.isEmpty()) return Page.empty();
        com.cabinet.backend.entity.Medecin medecin = opt.get();
        Sort sortObj;
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            if (parts.length == 2) {
                sortObj = Sort.by(Sort.Order.by(parts[0]).with(parts[1].equalsIgnoreCase("DESC") ? Sort.Direction.DESC : Sort.Direction.ASC));
            } else {
                sortObj = Sort.unsorted();
            }
        } else {
            sortObj = Sort.unsorted();
        }
        return dossierMedicalService.getAllDossiers(medecin.getCabinet().getId(), page, size, sortObj);
    }

    @GetMapping("/dossiers-medicaux/search")
    public java.util.List<com.cabinet.backend.dto.DossierMedicalListItemDTO> searchDossiers(@RequestParam("query") String query) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return java.util.List.of();
        String email = authentication.getName();
        java.util.Optional<com.cabinet.backend.entity.Medecin> opt = medecinRepository.findByEmail(email);
        if (opt.isEmpty()) return java.util.List.of();
        com.cabinet.backend.entity.Medecin medecin = opt.get();
        return dossierMedicalService.searchDossiers(medecin.getCabinet().getId(), query);
    }

    @GetMapping("/dossiers-medicaux/{dossierId}")
    public ResponseEntity<com.cabinet.backend.dto.DossierMedicalDetailDTO> dossierDetail(@org.springframework.web.bind.annotation.PathVariable java.util.UUID dossierId) {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return ResponseEntity.status(401).build();
        String email = authentication.getName();
        java.util.Optional<com.cabinet.backend.entity.Medecin> opt = medecinRepository.findByEmail(email);
        if (opt.isEmpty()) return ResponseEntity.status(401).build();
        com.cabinet.backend.entity.Medecin medecin = opt.get();
        com.cabinet.backend.dto.DossierMedicalDetailDTO dto = dossierMedicalService.getDossierDetail(medecin.getCabinet().getId(), dossierId);
        if (dto == null) return ResponseEntity.status(404).build();
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/dossiers-medicaux/stats")
    public com.cabinet.backend.dto.DossiersStatsDTO dossiersStats() {
        org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return new com.cabinet.backend.dto.DossiersStatsDTO();
        String email = authentication.getName();
        java.util.Optional<com.cabinet.backend.entity.Medecin> opt = medecinRepository.findByEmail(email);
        if (opt.isEmpty()) return new com.cabinet.backend.dto.DossiersStatsDTO();
        com.cabinet.backend.entity.Medecin medecin = opt.get();
        return dossierMedicalService.getDossiersStats(medecin.getCabinet().getId());
    }

    @GetMapping("/activite-mois")
    public ActiviteMoisDTO activiteMois() {
        return service.getActiviteMois();
    }

    @GetMapping("/profile")
    public ResponseEntity<MedecinProfileDTO> profile() {
        MedecinProfileDTO dto = service.getProfile();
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
