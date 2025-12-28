package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DossierMedicalDetailDTO {
    private UUID dossierId;
    private LocalDate dateCreation;

    private UUID patientId;
    private String nom;
    private String prenom;
    private String cin;
    private String sexe;
    private LocalDate dateNaissance;
    private String tel;

    private String antMedicaux;
    private String antChirug;
    private String allergies;
    private String traitement;
    private String habitudes;

    private List<ConsultationSummaryDTO> historiqueConsultations;
}

