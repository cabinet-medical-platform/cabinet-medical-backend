package com.cabinet.backend.dto;

import com.cabinet.backend.enums.ModePaiement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO utilisé lors de la CONFIRMATION DU PAIEMENT
 *
 * ➜ Le rendez-vous est déjà REALISEE
 * ➜ Le front envoie le mode de paiement
 * ➜ La facture est créée en base UNIQUEMENT après validation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmerPaiementDTO {

    /* =========================
       Rendez-vous concerné
       ========================= */
    private UUID rendezVousId;

    /* =========================
       Mode de paiement choisi
       ========================= */
    private ModePaiement modePaiement;

    /* =========================
       Assurance (optionnel)
       ========================= */
    private BigDecimal tauxCouverture;
}
