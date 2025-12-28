package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DossierMedicalListItemDTO {
    private UUID dossierId;
    private UUID patientId;
    private String nom;
    private String prenom;
    private String cin;
    private String sexe;
    private LocalDate dernierVisite;
}

