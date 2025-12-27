package com.cabinet.backend.dto.Admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDto {

    // KPI
    private long totalCabinets;
    private long totalMedecins;
    private long totalPatients;
    private long totalMedicaments;

    // Abonnements (stats globales)
    private SubscriptionStatsDto abonnementStats;

    // 🔥 DÉTAILS ABONNEMENTS
    private List<CabinetAbonnementDto> cabinetsAbonnements;

    // 🔥 CABINETS SANS MÉDECIN
    private List<CabinetSimpleDto> cabinetsSansMedecin;

    // Notifications
    private List<MedecinNotificationDto> medecinsANotifier;
}
