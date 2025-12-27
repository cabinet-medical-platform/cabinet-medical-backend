package com.cabinet.backend.service.Admin.impl;

import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.service.Admin.AdminAbonnementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminAbonnementServiceImpl implements AdminAbonnementService {

    private final CabinetRepository cabinetRepository;
    private final MedecinRepository medecinRepository;

    private static final int DUREE_ABONNEMENT_JOURS = 365;

    @Override
    public void verifierEtDesactiverCabinetsExpires() {

        LocalDate today = LocalDate.now();
        List<Cabinet> cabinets = cabinetRepository.findAll();

        for (Cabinet c : cabinets) {

            if (c.getDateDebutAbonnement() == null) continue;

            long joursEcoules = ChronoUnit.DAYS.between(
                    c.getDateDebutAbonnement(),
                    today
            );

            if (joursEcoules >= DUREE_ABONNEMENT_JOURS && Boolean.TRUE.equals(c.getActif())) {

                // 🔴 désactiver le cabinet
                c.setActif(false);

                // 🔴 désactiver le médecin s’il existe
                Medecin m = c.getMedecin();
                if (m != null && Boolean.TRUE.equals(m.getActif())) {
                    m.setActif(false);
                    medecinRepository.save(m);
                }

                cabinetRepository.save(c);
            }
        }
    }
}
