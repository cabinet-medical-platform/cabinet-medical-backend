package com.cabinet.backend.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class PatientDto {
    private UUID id;
    private String nom;
    private String prenom;
    private String cin;
    private LocalDate dateNaissance;
    private String sexe;
    private String typeMutuelle;
    private String tel;
}