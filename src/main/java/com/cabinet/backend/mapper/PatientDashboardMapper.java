package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.PatientDTO;
import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientDashboardMapper {

    public PatientDTO toDtoFromConsultation(Consultation c) {
        Patient p = c.getDossierMedical() != null ? c.getDossierMedical().getPatient() : (c.getRendezVous() != null ? c.getRendezVous().getPatient() : null);
        if (p == null) return null;
        PatientDTO dto = PatientDTO.builder()
                .id(p.getId())
                .nom(p.getNom())
                .cin(p.getCin())
                .dernierVisite(c.getDateConsultation() != null ? c.getDateConsultation().toString() : null)
                .condition(c.getDiagnostic())
                .dossierMedicalId(c.getDossierMedical() != null ? c.getDossierMedical().getIdDossier() : null)
                .build();
        return dto;
    }
}
