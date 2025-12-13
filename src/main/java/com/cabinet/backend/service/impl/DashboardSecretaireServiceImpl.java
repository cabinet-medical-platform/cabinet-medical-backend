package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.DashboardSecretaireResponse;
import com.cabinet.backend.dto.RendezVousTodayDTO;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.DashboardSecretaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardSecretaireServiceImpl implements DashboardSecretaireService {

    private final RendezVousRepository rendezVousRepository;

    @Override
    public DashboardSecretaireResponse getDashboardSecretaire() {

        // ✅ RDV du jour
        List<RendezVousTodayDTO> rdvToday =
                rendezVousRepository.findRendezVousDuJour()
                        .stream()
                        .map(r -> new RendezVousTodayDTO(
                                r.getHeureRdv().toString(),
                                r.getPatient().getNom() + " " + r.getPatient().getPrenom(),
                                r.getPatient().getCin(),
                                r.getMotif().name(),
                                r.getStatut().name()
                        ))
                        .toList();

        // ✅ Stats
        long rdvAujourdHui = rendezVousRepository.countByDateRV(LocalDate.now());
        long patientsEnAttente = rendezVousRepository.countByStatut(StatutRdv.PLANIFIE);

        return new DashboardSecretaireResponse(
                rdvAujourdHui,
                (long) patientsEnAttente,
                0L,
                0L,
                rdvToday
        );
    }
}
