package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.PatientDto;
import com.cabinet.backend.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    // ✅ Méthodes NON-STATIC
    public PatientDto toDto(Patient entity) {
        PatientDto dto = new PatientDto();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setCin(entity.getCin());
        dto.setDateNaissance(entity.getDateNaissance());
        dto.setTel(entity.getTel());
        return dto;
    }

    public Patient toEntity(PatientDto dto) {
        return Patient.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .cin(dto.getCin())
                .dateNaissance(dto.getDateNaissance())
                .tel(dto.getTel())
                .build();
    }

    public void updateEntity(PatientDto dto, Patient entity) {
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setCin(dto.getCin());
        entity.setDateNaissance(dto.getDateNaissance());
        entity.setTel(dto.getTel());
    }
}