package com.cabinet.backend.dto;

import com.cabinet.backend.enums.MotifRendezVous;
import com.cabinet.backend.enums.StatutRdv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * DTO pour le dashboard secrétaire
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousDashboardDTO {

    private UUID idRendezVous;
    private LocalDate dateRV;
    private LocalTime heureRdv;

    private String nom;
    private String prenom;
    private String cin;

    private MotifRendezVous motif;
    private StatutRdv statut;
}
