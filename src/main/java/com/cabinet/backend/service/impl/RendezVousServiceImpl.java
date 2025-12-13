package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousDashboardDTO;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.MotifRendezVous;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.RendezVousService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RendezVousServiceImpl implements RendezVousService {

    private final PatientRepository patientRepository;
    private final RendezVousRepository rendezVousRepository;

    // =====================
    // CREATE
    // =====================
    @Override
    public RendezVous create(CreateRendezVousRequest request) {

        Patient patient = patientRepository.findByCin(request.getCin())
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));

        RendezVous rdv = new RendezVous();
        rdv.setDateRV(request.getDate());
        rdv.setHeureRdv(request.getHeure());
        rdv.setMotif(MotifRendezVous.valueOf(request.getMotif()));
        rdv.setPatient(patient);

        return rendezVousRepository.save(rdv);
    }

    // =====================
    // DASHBOARD
    // =====================
    @Override
    public List<RendezVousDashboardDTO> getDashboard() {
        return rendezVousRepository.loadDashboard();
    }

    // =====================
    // UPDATE
    // =====================
    @Override
    public RendezVous update(UUID id, UpdateRendezVousRequest request) {

        RendezVous rdv = rendezVousRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable"));

        rdv.setDateRV(request.getDate());
        rdv.setHeureRdv(request.getHeure());
        rdv.setMotif(MotifRendezVous.valueOf(request.getMotif()));

        return rendezVousRepository.save(rdv);
    }

    // =====================
    // DELETE
    // =====================
    @Override
    public void delete(UUID id) {
        rendezVousRepository.deleteById(id);
    }
}
