package com.cabinet.backend.controller;

import com.cabinet.backend.dto.ConsultationCreateDTO;
import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/medecin/consultations")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ConsultationController {

    private final ConsultationService consultationService;
    private final MedecinRepository medecinRepository;

    @GetMapping
    public ResponseEntity<List<Consultation>> getMyConsultations() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Medecin medecin = medecinRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Medecin not found"));

        List<Consultation> consultations = consultationService.getConsultationsByMedecin(medecin.getId());
        return ResponseEntity.ok(consultations);
    }

    @PostMapping
    public ResponseEntity<?> createConsultation(
            @RequestBody ConsultationCreateDTO dto,
            @RequestParam UUID patientId
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Medecin medecin = medecinRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Medecin not found"));

        Consultation created = consultationService.createConsultation(dto, medecin.getId(), patientId);
        return ResponseEntity.ok(created.getIdConsultation());
    }
}
