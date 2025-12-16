package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.PatientDTO;
import com.cabinet.backend.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientDTO toDto(Patient entity) {
        if (entity == null) return null;
        return PatientDTO.builder()
                .id(entity.getId())
                .nom(entity.getNom())
                .cin(entity.getCin())
                .dernierVisite(null)
                .condition(null)
                .dossierMedicalId(entity.getDossierMedical() != null ? entity.getDossierMedical().getIdDossier() : null)
                .build();
    }

    public Patient toEntity(PatientDTO dto) {
        if (dto == null) return null;
        Patient p = new Patient();
        p.setNom(dto.getNom());
        p.setPrenom(dto.getPrenom());
        p.setCin(dto.getCin());
        p.setDateNaissance(dto.getDateNaissance());
        p.setTel(dto.getTel());
        return p;
    }

    public void updateEntity(PatientDTO dto, Patient entity) {
        if (dto == null || entity == null) return;
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setCin(dto.getCin());
        entity.setDateNaissance(dto.getDateNaissance());
        entity.setTel(dto.getTel());
    }
}
