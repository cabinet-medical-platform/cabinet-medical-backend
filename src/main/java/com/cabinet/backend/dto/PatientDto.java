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
public class PatientDto {
    private UUID id;
    private String nom;
    private String prenom;
    private String cin;
    private LocalDate dateNaissance;
    private String tel;
    private String sexe;
    private String dernierVisite;
    private String condition;
    private UUID dossierMedicalId;
}
