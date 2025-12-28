package com.cabinet.backend.controller;

import com.cabinet.backend.dto.ConsultationSummaryDTO;
import com.cabinet.backend.dto.DossierMedicalResponseDTO;
import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.entity.DossierMedical;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.repository.DossierMedicalRepository;
import com.cabinet.backend.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/medecin/patients")
@RequiredArgsConstructor
@CrossOrigin("*")
public class DossierMedicalController {

    private final PatientRepository patientRepository;

    @GetMapping("/{patientId}/dossier-medical")
    public ResponseEntity<DossierMedicalResponseDTO> getDossierMedical(@PathVariable UUID patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        DossierMedical dossier = patient.getDossierMedical();
        if (dossier == null) {
            throw new RuntimeException("Dossier Medical not found for this patient");
        }

        List<ConsultationSummaryDTO> history = Collections.emptyList();
        if (dossier.getHistoriqueConsultations() != null) {
            history = dossier.getHistoriqueConsultations().stream()
                    .map(this::mapToSummary)
                    .collect(Collectors.toList());
        }

        DossierMedicalResponseDTO response = DossierMedicalResponseDTO.builder()
                .idDossier(dossier.getIdDossier())
                .antMedicaux(dossier.getAntMedicaux())
                .antChirug(dossier.getAntChirug())
                .allergies(dossier.getAllergies())
                .traitement(dossier.getTraitement())
                .habitudes(dossier.getHabitudes())
                .historiqueConsultations(history)
                .build();

        return ResponseEntity.ok(response);
    }

    private ConsultationSummaryDTO mapToSummary(Consultation consultation) {
        return ConsultationSummaryDTO.builder()
                .idConsultation(consultation.getIdConsultation())
                .type(consultation.getType())
                .dateConsultation(consultation.getDateConsultation() != null ?
                        new java.sql.Date(consultation.getDateConsultation().getTime()).toLocalDate() : null)
                .diagnostic(consultation.getDiagnostic())
                .traitement(consultation.getTraitement())
                .build();
    }
}
