package com.cabinet.backend.dto;

import com.cabinet.backend.enums.MotifRendezVous;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class UpdateRendezVousRequest {

    // ===== PATIENT =====
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    private String tel;

    // ===== RENDEZ-VOUS =====
    @NotNull(message = "La date du rendez-vous est obligatoire")
    private LocalDate dateRV;

    @NotNull(message = "L'heure du rendez-vous est obligatoire")
    private LocalTime heureRdv;

    @NotNull(message = "Le motif est obligatoire")
    private MotifRendezVous motif;
}
