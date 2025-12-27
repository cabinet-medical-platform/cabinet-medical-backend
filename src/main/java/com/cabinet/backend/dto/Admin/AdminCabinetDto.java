package com.cabinet.backend.dto.Admin;

import com.cabinet.backend.enums.EtatAbonnement;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class AdminCabinetDto {

    private UUID id;
    private String nom;
    private String specialite;
    private String siege;
    private String logo;
    private Boolean actif;

    private LocalDate dateCreation;
    private LocalDate dateDebutAbonnement;

    private int joursRestants;
    private EtatAbonnement etatAbonnement;

    // 🔥 AJOUT OBLIGATOIRE
    private AdminMedecinMiniDto medecin;
}

