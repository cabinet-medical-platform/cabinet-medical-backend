package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.CreatePatientRequest;
import com.cabinet.backend.dto.PatientDto;
import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.List;

@Component
public class PatientMapper {

    /* ===============================
       ENTITY → DTO (LECTURE)
       =============================== */
    public PatientResponseDTO toDto(Patient entity) {

        PatientResponseDTO dto = new PatientResponseDTO();

        if (entity == null) {
            return dto;
        }

        // ===============================
        // INFOS DE BASE
        // ===============================
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setCin(entity.getCin());
        dto.setSexe(entity.getSexe());
        dto.setTypeMutuelle(entity.getTypeMutuelle());
        dto.setTel(entity.getTel());
        dto.setDateNaissance(entity.getDateNaissance());

        // ===============================
        // ÂGE (calcul automatique)
        // ===============================
        if (entity.getDateNaissance() != null) {
            dto.setAge(
                    Period.between(
                            entity.getDateNaissance(),
                            LocalDate.now()
                    ).getYears()
            );
        } else {
            dto.setAge(null);
        }

        // ===============================
        // CONSULTATIONS & DERNIÈRE VISITE
        // ===============================
        List<RendezVous> rdvs = entity.getRendezVous();

        if (rdvs != null && !rdvs.isEmpty()) {

            long nbConsultations = rdvs.stream()
                    .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                    .count();

            dto.setNbConsultations(nbConsultations);

            dto.setDerniereVisite(
                    rdvs.stream()
                            .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                            .map(RendezVous::getDateRV)
                            .max(Comparator.naturalOrder())
                            .orElse(null)
            );

        } else {
            dto.setNbConsultations(0L);
            dto.setDerniereVisite(null);
        }

        return dto;
    }

    /* ===============================
       CREATE DTO → ENTITY
       =============================== */
    public Patient toEntity(CreatePatientRequest dto, Cabinet cabinet) {

        return Patient.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .cin(dto.getCin())
                .dateNaissance(dto.getDateNaissance())
                .sexe(dto.getSexe())
                .typeMutuelle(dto.getTypeMutuelle())
                .tel(dto.getTel())
                .cabinet(cabinet)
                .build();
    }

    /* ===============================
       UPDATE ENTITY
       =============================== */
    public void updateEntity(CreatePatientRequest dto, Patient entity) {

        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setCin(dto.getCin());
        entity.setDateNaissance(dto.getDateNaissance());
        entity.setSexe(dto.getSexe());
        entity.setTypeMutuelle(dto.getTypeMutuelle());
        entity.setTel(dto.getTel());
    }
    public PatientDto toPatientDto(Patient patient) {
        if (patient == null) {
            return null;
        }

        String derniereVisiteStr = null;
        if (patient.getRendezVous() != null) {
            derniereVisiteStr = patient.getRendezVous().stream()
                    .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                    .map(RendezVous::getDateRV)
                    .max(Comparator.naturalOrder())
                    .map(LocalDate::toString)
                    .orElse(null);
        }

        return PatientDto.builder()
                .id(patient.getId())
                .nom(patient.getNom())
                .prenom(patient.getPrenom())
                .cin(patient.getCin())
                .dateNaissance(patient.getDateNaissance())
                .tel(patient.getTel())
                .sexe(patient.getSexe())
                .dernierVisite(derniereVisiteStr)
                .dossierMedicalId(patient.getDossierMedical() != null ? patient.getDossierMedical().getIdDossier() : null)
                .build();
    }

    public Patient toEntity(PatientDto dto) {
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
