package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.DashboardSecretaireDTO;
import com.cabinet.backend.dto.RendezVousDashboardDTO;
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
    public DashboardSecretaireDTO loadDashboard() {

        LocalDate today = LocalDate.now();

        // ✅ RDV DU JOUR + FUTURS (PLANIFIE / CONFIRMEE)
        List<RendezVousDashboardDTO> rendezVousDuJour =
                rendezVousRepository.findRdvDuJourEtFuturs(today);

        // ✅ SALLE D’ATTENTE
        List<RendezVousDashboardDTO> salleAttente =
                rendezVousRepository.findSalleAttente();

        // ✅ PATIENT EN CONSULTATION
        List<RendezVousDashboardDTO> patientEnConsultation =
                rendezVousRepository.findPatientEnConsultation();

        // ✅ COMPTEURS
        long totalRdvAujourdhui = rendezVousDuJour.size();
        long patientsEnAttente = salleAttente.size();
        long patientsEnConsultationCount = patientEnConsultation.size();

        return new DashboardSecretaireDTO(
                totalRdvAujourdhui,
                patientsEnAttente,
                patientsEnConsultationCount,
                rendezVousDuJour,
                salleAttente,
                patientEnConsultation
        );
    }
}
