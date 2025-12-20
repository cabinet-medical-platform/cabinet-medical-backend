package com.cabinet.backend.mapper;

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
       ENTITY → DTO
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
        dto.setDateNaissance(entity.getDateNaissance()); // LocalDate

        // ===============================
        // CABINET
        // ===============================
        if (entity.getCabinet() != null) {
            dto.setCabinetId(entity.getCabinet().getId());
        }

        // ===============================
        // ÂGE (LocalDate → LocalDate)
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

            // ✅ Nombre de consultations = RDV REALISEE
            long nbConsultations = rdvs.stream()
                    .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                    .count();

            dto.setNbConsultations(nbConsultations);

            // ✅ Dernière visite = max(dateRV) des RDV REALISEE
            dto.setDerniereVisite(
                    rdvs.stream()
                            .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                            .map(RendezVous::getDateRV) // LocalDate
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
       DTO → ENTITY (CREATE)
       =============================== */
    public Patient toEntity(PatientResponseDTO dto, Cabinet cabinet) {

        return Patient.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .cin(dto.getCin())
                .dateNaissance(dto.getDateNaissance()) // LocalDate
                .sexe(dto.getSexe())
                .typeMutuelle(dto.getTypeMutuelle())
                .tel(dto.getTel())
                .cabinet(cabinet)
                .build();
    }

    /* ===============================
       UPDATE ENTITY
       =============================== */
    public void updateEntity(PatientResponseDTO dto, Patient entity) {

        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setCin(dto.getCin());
        entity.setDateNaissance(dto.getDateNaissance()); // LocalDate
        entity.setSexe(dto.getSexe());
        entity.setTypeMutuelle(dto.getTypeMutuelle());
        entity.setTel(dto.getTel());
    }
}
