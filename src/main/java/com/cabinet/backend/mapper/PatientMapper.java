package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.PatientDTO;
import com.cabinet.backend.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public PatientDTO toDto(Patient patient) {
        if (patient == null) {
            return null;
        }
        return PatientDTO.builder()
                .id(patient.getId())
                .nom(patient.getNom())
                .prenom(patient.getPrenom())
                .cin(patient.getCin())
                .dateNaissance(patient.getDateNaissance())
                .tel(patient.getTel())
                .sexe(patient.getSexe())
                .dossierMedicalId(patient.getDossierMedical() != null ? patient.getDossierMedical().getIdDossier() : null)
                .build();
    }

    public Patient toEntity(PatientDTO dto) {
        if (dto == null) {
            return null;
        }
        return Patient.builder()
                .id(dto.getId())
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .cin(dto.getCin())
                .dateNaissance(dto.getDateNaissance())
                .tel(dto.getTel())
                .sexe(dto.getSexe())
                .build();
    }
}
