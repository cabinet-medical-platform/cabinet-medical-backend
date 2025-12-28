package com.cabinet.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateRendezVousRequest {

    /* ================= PATIENT ================= */

    @NotBlank
    private String cin;

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    private String tel;

    /* ================= RENDEZ-VOUS ================= */

    @NotNull
    private LocalDate dateRV;     // date du rendez-vous

    @NotNull
    private LocalTime heureRdv;   // heure du rendez-vous

    @NotBlank
    private String motif;         // CONSULTATION / CONTROLE
}
