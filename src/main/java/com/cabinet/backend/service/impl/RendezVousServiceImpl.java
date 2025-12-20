package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.MotifRendezVous;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.RendezVousService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RendezVousServiceImpl implements RendezVousService {

    private final PatientRepository patientRepository;
    private final RendezVousRepository rendezVousRepository;
    private final CabinetRepository cabinetRepository;

    /* ================= UTIL ================= */

    private Cabinet getCurrentCabinet() {
        return cabinetRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Aucun cabinet trouvé en base"));
    }

    /* ================= CREATE ================= */

    @Override
    public RendezVous createPatientAndRdv(CreateRendezVousRequest request) {

        /* ================= 1️⃣ CABINET ================= */

        Cabinet cabinet = getCurrentCabinet();

        /* ================= 2️⃣ PATIENT ================= */

        Patient patient = patientRepository.findByCin(request.getCin())
                .orElseGet(() -> {
                    Patient newPatient = Patient.builder()
                            .cin(request.getCin())
                            .nom(request.getNom())
                            .prenom(request.getPrenom())
                            .tel(request.getTel())
                            .cabinet(cabinet) // ✅ MANAGED
                            .build();
                    return patientRepository.save(newPatient);
                });

        /* ================= 3️⃣ VALIDATION HORAIRE ================= */

        LocalTime heureDebut = request.getHeureRdv();
        LocalTime heureFin = heureDebut.plusMinutes(30);

        if (heureDebut.isBefore(LocalTime.of(9, 0)) ||
                heureFin.isAfter(LocalTime.of(17, 0))) {
            throw new RuntimeException("Les rendez-vous doivent être entre 09:00 et 17:00");
        }

        /* ================= 4️⃣ CONFLITS ================= */

        long conflits = rendezVousRepository.countConflits(
                request.getDateRV(),
                heureDebut,
                heureFin
        );

        if (conflits > 0) {
            throw new RuntimeException("Ce créneau est déjà occupé");
        }

        /* ================= 5️⃣ CRÉATION RDV ================= */

        RendezVous rdv = RendezVous.builder()
                .patient(patient)
                .cabinet(cabinet)
                .dateRV(request.getDateRV())
                .heureRdv(heureDebut)
                .motif(MotifRendezVous.valueOf(request.getMotif()))
                .statut(StatutRdv.PLANIFIE)
                .build();

        return rendezVousRepository.save(rdv);
    }

    /* ================= WORKFLOW ================= */

    @Override
    public void patientArrive(UUID rdvId) {

        RendezVous rdv = getRdv(rdvId);

        if (rdv.getStatut() != StatutRdv.PLANIFIE &&
                rdv.getStatut() != StatutRdv.CONFIRMEE) {
            throw new IllegalStateException(
                    "Le patient ne peut pas arriver avec le statut : " + rdv.getStatut()
            );
        }

        rdv.setStatut(StatutRdv.EN_ATTENTE);
        rendezVousRepository.save(rdv);
    }

    @Override
    public void startConsultation(UUID rdvId) {

        RendezVous rdv = getRdv(rdvId);

        if (rdv.getStatut() != StatutRdv.EN_ATTENTE) {
            throw new RuntimeException("Le patient n'est pas en salle d'attente");
        }

        rdv.setStatut(StatutRdv.EN_CONSULTATION);
        rendezVousRepository.save(rdv);
    }

    @Override
    public void endConsultation(UUID rdvId) {

        RendezVous rdv = getRdv(rdvId);

        if (rdv.getStatut() != StatutRdv.EN_CONSULTATION) {
            throw new IllegalStateException("Le patient n'est pas en consultation");
        }

        rdv.setStatut(StatutRdv.REALISEE);
        rendezVousRepository.save(rdv);
    }

    /* ================= UPDATE ================= */

    @Override
    public RendezVous update(UUID rdvId, UpdateRendezVousRequest request) {

        RendezVous rdv = getRdv(rdvId);
        Patient patient = rdv.getPatient();

        // Update patient
        patient.setNom(request.getNom());
        patient.setPrenom(request.getPrenom());
        patient.setTel(request.getTel());
        patientRepository.save(patient);

        // Validation horaire
        LocalTime heureDebut = request.getHeureRdv();
        LocalTime heureFin = heureDebut.plusMinutes(30);

        if (heureDebut.isBefore(LocalTime.of(9, 0)) ||
                heureFin.isAfter(LocalTime.of(17, 0))) {
            throw new RuntimeException("Les rendez-vous doivent être entre 09:00 et 17:00");
        }

        // Conflits (exclure soi-même)
        long conflits = rendezVousRepository.countConflitsExcludingSelf(
                rdvId,
                request.getDateRV(),
                heureDebut,
                heureFin
        );

        if (conflits > 0) {
            throw new RuntimeException("Ce créneau est déjà occupé");
        }

        rdv.setDateRV(request.getDateRV());
        rdv.setHeureRdv(heureDebut);
        rdv.setMotif(request.getMotif());

        return rendezVousRepository.save(rdv);
    }

    /* ================= DELETE ================= */

    @Override
    public void delete(UUID rdvId) {
        rendezVousRepository.deleteById(rdvId);
    }

    /* ================= UTIL ================= */

    private RendezVous getRdv(UUID id) {
        return rendezVousRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable"));
    }
}
