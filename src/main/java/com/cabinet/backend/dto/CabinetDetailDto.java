package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabinetDetailDto {
    private String id;
    private String nom;
    private String specialite;
    private String siege;
    private Boolean actif;
    private String medecinNom;
    private String medecinEmail;
    private Integer nombrePatients;
    private LocalDate dateCreation;
    private Integer joursRestants; // Pour les alertes d'abonnement
}