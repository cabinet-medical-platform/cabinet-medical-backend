package com.cabinet.backend.dto;

import com.cabinet.backend.enums.MotifRendezVous;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * DTO utilisé pour la FACTURATION VIRTUELLE (FRONT ONLY)
 *
 * ➜ Rendez-vous REALISEE
 * ➜ Aucune facture encore enregistrée
 * ➜ Le front génère la facture automatiquement
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousAEncaisserDTO {

    /* =========================
       Identité RDV
       ========================= */
    private UUID rendezVousId;

    /* =========================
       Patient
       ========================= */
    private String patientNom;
    private String patientCin;

    /* =========================
       Détails RDV
       ========================= */
    private MotifRendezVous motif;
    private LocalDate dateRdv;
    private LocalTime heureRdv;

    /* =========================
       Facturation (estimée)
       ========================= */
    private BigDecimal montantEstime;
}
