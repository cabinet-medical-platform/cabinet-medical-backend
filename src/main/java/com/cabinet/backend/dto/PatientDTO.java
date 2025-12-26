package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDTO {
    private UUID id;
    private String nom;
    private String prenom;
    private String cin;
    private java.time.LocalDate dateNaissance;
    private String tel;
    private String sexe;
    private String dernierVisite;
    private String condition;
    private UUID dossierMedicalId;


}
