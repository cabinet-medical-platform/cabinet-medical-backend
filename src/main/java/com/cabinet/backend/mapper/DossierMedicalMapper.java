package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.ConsultationSummaryDTO;
import com.cabinet.backend.dto.DossierMedicalDetailDTO;
import com.cabinet.backend.dto.DossierMedicalListItemDTO;
import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.entity.DossierMedical;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DossierMedicalMapper {

    public DossierMedicalListItemDTO toListItem(DossierMedical d) {
        if (d == null || d.getPatient() == null) return null;
        java.time.LocalDate last = null;
        if (d.getHistoriqueConsultations() != null && !d.getHistoriqueConsultations().isEmpty()) {
            last = d.getHistoriqueConsultations().stream()
                    .map(Consultation::getDateConsultation)
                    .filter(java.util.Objects::nonNull)
                    .map(date -> new java.sql.Date(date.getTime()).toLocalDate())
                    .max(java.time.LocalDate::compareTo)
                    .orElse(null);
        } else {
            last = d.getDateCreation();
        }
        return DossierMedicalListItemDTO.builder()
                .dossierId(d.getIdDossier())
                .patientId(d.getPatient().getId())
                .nom(d.getPatient().getNom())
                .prenom(d.getPatient().getPrenom())
                .cin(d.getPatient().getCin())
                .sexe(d.getPatient().getSexe())
                .dernierVisite(last)
                .build();
    }

    public DossierMedicalDetailDTO toDetail(DossierMedical d, List<Consultation> consultationsDesc) {
        if (d == null || d.getPatient() == null) return null;
        return DossierMedicalDetailDTO.builder()
                .dossierId(d.getIdDossier())
                .dateCreation(d.getDateCreation())
                .patientId(d.getPatient().getId())
                .nom(d.getPatient().getNom())
                .prenom(d.getPatient().getPrenom())
                .cin(d.getPatient().getCin())
                .sexe(d.getPatient().getSexe())
                .dateNaissance(d.getPatient().getDateNaissance())
                .tel(d.getPatient().getTel())
                .antMedicaux(d.getAntMedicaux())
                .antChirug(d.getAntChirug())
                .allergies(d.getAllergies())
                .traitement(d.getTraitement())
                .habitudes(d.getHabitudes())
                .historiqueConsultations(mapConsultations(consultationsDesc))
                .build();
    }

    private List<ConsultationSummaryDTO> mapConsultations(List<Consultation> consultations) {
        if (consultations == null) return java.util.Collections.emptyList();
        return consultations.stream()
                .sorted(Comparator.comparing(Consultation::getDateConsultation, Comparator.nullsLast(java.util.Date::compareTo)).reversed())
                .map(c -> ConsultationSummaryDTO.builder()
                        .idConsultation(c.getIdConsultation())
                        .type(c.getType())
                        .dateConsultation(c.getDateConsultation() != null ? new java.sql.Date(c.getDateConsultation().getTime()).toLocalDate() : null)
                        .diagnostic(c.getDiagnostic())
                        .traitement(c.getTraitement())
                        .build())
                .collect(Collectors.toList());
    }
}

