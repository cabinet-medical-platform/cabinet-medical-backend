package com.cabinet.backend.service.Admin.impl;

import com.cabinet.backend.dto.Admin.*;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.MedicamentRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.service.Admin.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final CabinetRepository cabinetRepository;
    private final MedecinRepository medecinRepository;
    private final PatientRepository patientRepository;
    private final MedicamentRepository medicamentRepository;

    private static final int DUREE_ABONNEMENT_JOURS = 365;

    @Override
    public AdminDashboardDto getDashboard() {

        AdminDashboardDto dto = new AdminDashboardDto();
        LocalDate today = LocalDate.now();

        // KPI
        dto.setTotalCabinets(cabinetRepository.count());
        dto.setTotalMedecins(medecinRepository.count());
        dto.setTotalPatients(patientRepository.count());
        dto.setTotalMedicaments(medicamentRepository.count());

        List<CabinetAbonnementDto> abonnements = new ArrayList<>();

        long actifs = 0;
        long alertes = 0;
        long expires = 0;

        for (Cabinet c : cabinetRepository.findAll()) {

            if (c.getDateDebutAbonnement() == null) continue;

            long joursEcoules = ChronoUnit.DAYS.between(
                    c.getDateDebutAbonnement(),
                    today
            );

            long joursRestants = DUREE_ABONNEMENT_JOURS - joursEcoules;

            String etat;
            if (joursRestants <= 0) {
                etat = "EXPIRE";
                expires++;
            } else if (joursRestants <= 7) {
                etat = "ALERTE";
                alertes++;
            } else {
                etat = "ACTIF";
                actifs++;
            }

            abonnements.add(
                    new CabinetAbonnementDto(
                            c.getNom(),
                            joursRestants,
                            etat
                    )
            );
        }

        dto.setCabinetsAbonnements(abonnements);
        dto.setAbonnementStats(
                new SubscriptionStatsDto(actifs, alertes, expires)
        );

        // Cabinets sans médecin
        dto.setCabinetsSansMedecin(
                cabinetRepository.findByMedecinIsNullAndActifTrue()
                        .stream()
                        .map(c -> new CabinetSimpleDto(c.getId(), c.getNom()))
                        .toList()
        );

        // Médecins à notifier (ALERTE ≤ 7 jours)
        List<MedecinNotificationDto> notifications = new ArrayList<>();

        for (Cabinet c : cabinetRepository.findAll()) {

            if (c.getMedecin() == null || c.getDateDebutAbonnement() == null) continue;

            long joursEcoules = ChronoUnit.DAYS.between(
                    c.getDateDebutAbonnement(),
                    today
            );

            long joursRestants = DUREE_ABONNEMENT_JOURS - joursEcoules;

            if (joursRestants > 0 && joursRestants <= 7) {
                Medecin m = c.getMedecin();
                notifications.add(
                        new MedecinNotificationDto(
                                m.getNom(),
                                m.getPrenom(),
                                c.getNom()
                        )
                );
            }
        }

        dto.setMedecinsANotifier(notifications);

        return dto;
    }

}
