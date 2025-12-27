package com.cabinet.backend.service;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousStatsDTO;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface RendezVousGestionService {

    /* =========================
       LISTES
       ========================= */

    List<RendezVous> getRendezVousByDate(LocalDate date);

    List<RendezVous> getRendezVousBetween(LocalDate start, LocalDate end);

    List<RendezVous> getRendezVousByStatut(StatutRdv statut);

    /* =========================
       ACTIONS RDV
       ========================= */

    // ❌ Annuler un rendez-vous
    RendezVous annuler(UUID rdvId);

    // 🔁 Reporter date + heure
    RendezVous reporter(UUID rdvId, LocalDate date, LocalTime heure);

    // 🔄 Changer uniquement le statut
    RendezVous changerStatut(UUID rdvId, StatutRdv statut);

    // ➕ Ajouter un rendez-vous (patient existant ou nouveau via CIN)
    RendezVous ajouterRendezVous(CreateRendezVousRequest request);

    // ✏️ Modifier rendez-vous + infos patient
    RendezVous modifierRendezVous(
            UUID rdvId,
            UpdateRendezVousRequest request
    );

    // 🗑️ Supprimer un rendez-vous
    void supprimerRendezVous(UUID rdvId);

    /* =========================
       STATISTIQUES
       ========================= */

    RendezVousStatsDTO getStatistiques();
}
