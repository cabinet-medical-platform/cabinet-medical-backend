package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreatePatientRequest;
import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.PatientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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
    private Medecin currentMedecin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String email = authentication.getName();
        return medecinRepository.findByEmail(email).orElse(null);
    }

    @Override
    public List<PatientDTO> getAll() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();

        return patientRepository.findByCabinetId(medecin.getCabinet().getId())
                .stream()
                .map(patientMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PatientDTO getById(UUID id) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return null;

        return patientRepository.findById(id)
                .filter(p -> p.getCabinet().getId().equals(medecin.getCabinet().getId()))
                .map(patientMapper::toDto)
                .orElse(null);
    }

    @Override
    public PatientDTO add(PatientDTO dto) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return null;

        com.cabinet.backend.entity.Patient patient = patientMapper.toEntity(dto);
        patient.setCabinet(medecin.getCabinet());

        com.cabinet.backend.entity.Patient saved = patientRepository.save(patient);
        return patientMapper.toDto(saved);
    }

    @Override
    public PatientDTO update(UUID id, PatientDTO dto) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return null;

        return patientRepository.findById(id)
                .filter(p -> p.getCabinet().getId().equals(medecin.getCabinet().getId()))
                .map(existing -> {
                    existing.setNom(dto.getNom());
                    existing.setPrenom(dto.getPrenom());
                    existing.setCin(dto.getCin());
                    existing.setDateNaissance(dto.getDateNaissance());
                    existing.setTel(dto.getTel());
                    existing.setSexe(dto.getSexe());
                    return patientRepository.save(existing);
                })
                .map(patientMapper::toDto)
                .orElse(null);
    }

    @Override
    public void delete(UUID id) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return;

        patientRepository.findById(id)
                .filter(p -> p.getCabinet().getId().equals(medecin.getCabinet().getId()))
                .ifPresent(patientRepository::delete);
    }

    @Override
    public List<PatientDTO> searchPatients(String query) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();

        return patientRepository.searchPatients(medecin.getCabinet().getId(), "%" + query.toLowerCase() + "%")
                .stream()
                .map(patientMapper::toDto)
                .collect(Collectors.toList());
    }
    @Override
    public PatientStatsDTO getPatientStats() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return new PatientStatsDTO();

        UUID cabinetId = medecin.getCabinet().getId();

        long total = patientRepository.countByCabinetId(cabinetId);

        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = now.with(TemporalAdjusters.lastDayOfMonth());

        long newThisMonth = patientRepository.countByCabinetIdAndDossierMedical_DateCreationBetween(cabinetId, startOfMonth, endOfMonth);

        LocalDate startOfLastMonth = startOfMonth.minusMonths(1);
        LocalDate endOfLastMonth = endOfMonth.minusMonths(1);

        long newLastMonth = patientRepository.countByCabinetIdAndDossierMedical_DateCreationBetween(cabinetId, startOfLastMonth, endOfLastMonth);

        double growth = 0.0;
        if (newLastMonth > 0) {
            growth = ((double) (newThisMonth - newLastMonth) / newLastMonth) * 100;
        } else if (newThisMonth > 0) {
            growth = 100.0;
        }

        // CORRECTION ICI : Utilisation de "H" et "F" pour la requête BDD
        Map<String, Long> genderMap = new HashMap<>();
        genderMap.put("HOMME", patientRepository.countByCabinetIdAndSexe(cabinetId, "H"));
        genderMap.put("FEMME", patientRepository.countByCabinetIdAndSexe(cabinetId, "F"));

        return PatientStatsDTO.builder()
                .totalPatients(total)
                .nouveauxPatientsMois(newThisMonth)
                .croissance(growth)
                .repartitionGenre(genderMap)
                .build();
    }
}
