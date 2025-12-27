package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreatePatientRequest;
import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.PatientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final RendezVousRepository rendezVousRepository;
    private final CabinetRepository cabinetRepository;

    public PatientServiceImpl(
            PatientRepository patientRepository,
            RendezVousRepository rendezVousRepository,
            CabinetRepository cabinetRepository
    ) {
        this.patientRepository = patientRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.cabinetRepository = cabinetRepository;
    }

    /* ===============================
       CABINET (mono-cabinet)
       =============================== */
    private Cabinet getCurrentCabinet() {
        return cabinetRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Aucun cabinet trouvé"));
    }

    /* ===============================
       PATIENTS
       =============================== */

    @Override
    public List<PatientResponseDTO> getAll() {

        Cabinet cabinet = getCurrentCabinet();

        List<PatientResponseDTO> patients =
                patientRepository.findByCabinet_Id(cabinet.getId())
                        .stream()
                        .map(PatientResponseDTO::fromEntity)
                        .toList();

        // ✅ Injecter le statut RDV
        patients.forEach(dto -> {
            List<StatutRdv> statuts =
                    rendezVousRepository.findStatutsByPatient(dto.getId());

            dto.setStatut(statuts.isEmpty() ? null : statuts.get(0));
        });

        return patients;
    }

    @Override
    public Page<PatientResponseDTO> getAll(int page, int size) {

        Cabinet cabinet = getCurrentCabinet();

        Page<PatientResponseDTO> result =
                patientRepository
                        .findByCabinet_Id(
                                cabinet.getId(),
                                PageRequest.of(page, size)
                        )
                        .map(PatientResponseDTO::fromEntity);

        // ✅ Injecter le statut RDV
        result.forEach(dto -> {
            List<StatutRdv> statuts =
                    rendezVousRepository.findStatutsByPatient(dto.getId());

            dto.setStatut(statuts.isEmpty() ? null : statuts.get(0));
        });

        return result;
    }

    @Override
    public PatientResponseDTO getById(UUID id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));

        PatientResponseDTO dto =
                PatientResponseDTO.fromEntity(patient);

        List<StatutRdv> statuts =
                rendezVousRepository.findStatutsByPatient(id);

        dto.setStatut(statuts.isEmpty() ? null : statuts.get(0));

        return dto;
    }

    @Override
    public PatientResponseDTO add(CreatePatientRequest dto) {

        Cabinet cabinet = getCurrentCabinet();

        patientRepository.findByCin(dto.getCin()).ifPresent(p -> {
            throw new RuntimeException(
                    "Un patient avec ce CIN existe déjà"
            );
        });

        Patient patient = Patient.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .cin(dto.getCin())
                .dateNaissance(dto.getDateNaissance())
                .sexe(dto.getSexe())
                .tel(dto.getTel())
                .typeMutuelle(dto.getTypeMutuelle())
                .cabinet(cabinet)
                .build();

        patientRepository.save(patient);

        return PatientResponseDTO.fromEntity(patient);
    }

    @Override
    public PatientResponseDTO update(UUID id, CreatePatientRequest dto) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Patient introuvable"));

        patient.setNom(dto.getNom());
        patient.setPrenom(dto.getPrenom());
        patient.setDateNaissance(dto.getDateNaissance());
        patient.setSexe(dto.getSexe());
        patient.setTel(dto.getTel());
        patient.setTypeMutuelle(dto.getTypeMutuelle());

        patientRepository.save(patient);

        return PatientResponseDTO.fromEntity(patient);
    }

    @Override
    public void delete(UUID id) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Patient introuvable"));

        patientRepository.delete(patient);
    }

    @Override
    public Page<PatientResponseDTO> search(String q, int page, int size) {

        Cabinet cabinet = getCurrentCabinet();

        Page<PatientResponseDTO> result =
                patientRepository
                        .searchOrdered(
                                cabinet.getId(),
                                q,
                                PageRequest.of(page, size)
                        )
                        .map(PatientResponseDTO::fromEntity);

        // 🔁 Enrichir chaque patient avec le statut RDV le plus pertinent
        result.forEach(dto -> {
            List<StatutRdv> statuts =
                    rendezVousRepository.findStatutsByPatient(dto.getId());

            dto.setStatut(
                    statuts.isEmpty() ? null : statuts.get(0)
            );
        });

        return result;
    }


    /* ===============================
       DASHBOARD STATS
       =============================== */

    @Override
    public PatientStatsDTO getStats() {

        Cabinet cabinet = getCurrentCabinet();

        LocalDateTime startOfThisMonthDT =
                LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime nowDT = LocalDateTime.now();

        LocalDate startOfThisMonth =
                LocalDate.now().withDayOfMonth(1);
        LocalDate today = LocalDate.now();

        LocalDate startOfLastMonth =
                startOfThisMonth.minusMonths(1);
        LocalDate endOfLastMonth =
                startOfThisMonth.minusDays(1);

        long totalPatients =
                patientRepository.countByCabinet_Id(
                        cabinet.getId()
                );

        long nouveauxCeMois =
                patientRepository.countPatientsCreatedBetween(
                        cabinet.getId(),
                        startOfThisMonthDT,
                        nowDT
                );

        long consultationsCeMois =
                rendezVousRepository.countConsultationsBetween(
                        cabinet.getId(),
                        startOfThisMonth,
                        today
                );

        long consultationsMoisPrecedent =
                rendezVousRepository.countConsultationsBetween(
                        cabinet.getId(),
                        startOfLastMonth,
                        endOfLastMonth
                );

        double evolution =
                consultationsMoisPrecedent == 0
                        ? (consultationsCeMois > 0 ? 100.0 : 0.0)
                        : ((double) (
                        consultationsCeMois
                                - consultationsMoisPrecedent
                ) / consultationsMoisPrecedent) * 100;

        return new PatientStatsDTO(
                totalPatients,
                nouveauxCeMois,
                evolution,
                consultationsCeMois
        );
    }
}
