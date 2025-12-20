package com.cabinet.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientResponseDTO {

    /* ===============================
       IDENTITÉ
       =============================== */
    private UUID id;
    private String nom;
    private String prenom;
    private String cin;

    /* ===============================
       INFOS PERSONNELLES
       =============================== */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateNaissance;   // ✅ LocalDate
    private Integer age;

    private String sexe;
    private String typeMutuelle;
    private String tel;

    /* ===============================
       CONTEXTE
       =============================== */
    private UUID cabinetId;

    /* ===============================
       DASHBOARD
       =============================== */
    private Long nbConsultations;
    private LocalDate derniereVisite;
}
