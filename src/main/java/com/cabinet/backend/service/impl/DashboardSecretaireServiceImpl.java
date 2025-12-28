package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.DashboardSecretaireDTO;
import com.cabinet.backend.dto.RendezVousDashboardDTO;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.repository.SecretaireRepository;
import com.cabinet.backend.service.DashboardSecretaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardSecretaireServiceImpl implements DashboardSecretaireService {

    private final RendezVousRepository rendezVousRepository;
    private final CabinetRepository cabinetRepository;
    private final SecretaireRepository secretaireRepository;

    private Cabinet getCurrentCabinet() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            var secretaireOpt = secretaireRepository.findByEmail(email);
            if (secretaireOpt.isPresent()) {
                return secretaireOpt.get().getCabinet();
            }
        }
        return cabinetRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Aucun cabinet trouvé"));
    }

    @Override
    public DashboardSecretaireDTO loadDashboard() {

        Cabinet cabinet = getCurrentCabinet();
        UUID cabinetId = cabinet.getId();
        LocalDate today = LocalDate.now();

        // ✅ RDV DU JOUR + FUTURS (PLANIFIE / CONFIRMEE)
        List<RendezVousDashboardDTO> rendezVousDuJour =
                rendezVousRepository.findRdvDuJourEtFuturs(cabinetId, today);

        // ✅ SALLE D’ATTENTE
        List<RendezVousDashboardDTO> salleAttente =
                rendezVousRepository.findSalleAttente(cabinetId);

        // ✅ PATIENT EN CONSULTATION
        List<RendezVousDashboardDTO> patientEnConsultation =
                rendezVousRepository.findPatientEnConsultation(cabinetId);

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
