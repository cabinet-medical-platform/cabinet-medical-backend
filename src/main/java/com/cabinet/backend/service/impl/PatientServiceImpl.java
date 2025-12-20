package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.mapper.PatientMapper;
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
    private final PatientMapper mapper;

    public PatientServiceImpl(
            PatientRepository patientRepository,
            RendezVousRepository rendezVousRepository,
            CabinetRepository cabinetRepository,
            PatientMapper mapper
    ) {
        this.patientRepository = patientRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.cabinetRepository = cabinetRepository;
        this.mapper = mapper;
    }

    // ==================================================
    // UTIL : récupérer le cabinet depuis la DB
    // ==================================================
    private Cabinet getCurrentCabinet() {
        return cabinetRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Aucun cabinet trouvé en base"));
    }

    // ==================================================
    // PATIENTS
    // ==================================================

    @Override
    public List<PatientResponseDTO> getAll() {
        Cabinet cabinet = getCurrentCabinet();

        return patientRepository.findByCabinet_Id(cabinet.getId())
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public Page<PatientResponseDTO> getAll(int page, int size) {
        Cabinet cabinet = getCurrentCabinet();

        return patientRepository
                .findByCabinet_Id(cabinet.getId(), PageRequest.of(page, size))
                .map(mapper::toDto);
    }

    @Override
    public PatientResponseDTO getById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));
        return mapper.toDto(patient);
    }

    @Override
    public PatientResponseDTO add(PatientResponseDTO dto) {

        Cabinet cabinet = getCurrentCabinet();

        patientRepository.findByCin(dto.getCin()).ifPresent(p -> {
            throw new RuntimeException("Un patient avec ce CIN existe déjà");
        });

        Patient patient = mapper.toEntity(dto, cabinet);

        return mapper.toDto(patientRepository.save(patient));
    }

    @Override
    public PatientResponseDTO update(UUID id, PatientResponseDTO dto) {

        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));

        mapper.updateEntity(dto, patient);

        return mapper.toDto(patientRepository.save(patient));
    }

    @Override
    public void delete(UUID id) {
        patientRepository.deleteById(id);
    }

    @Override
    public Page<PatientResponseDTO> search(String q, int page, int size) {
        Cabinet cabinet = getCurrentCabinet();

        return patientRepository
                .search(cabinet.getId(), q, PageRequest.of(page, size))
                .map(mapper::toDto);
    }

    // ==================================================
    // DASHBOARD STATS
    // ==================================================

    @Override
    public PatientStatsDTO getStats() {

        Cabinet cabinet = getCurrentCabinet();

        LocalDateTime startOfThisMonthDT =
                LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime nowDT = LocalDateTime.now();

        LocalDate startOfThisMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate today = LocalDate.now();

        LocalDate startOfLastMonth = startOfThisMonth.minusMonths(1);
        LocalDate endOfLastMonth = startOfThisMonth.minusDays(1);

        long totalPatients =
                patientRepository.countByCabinet_Id(cabinet.getId());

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

        double evolution;
        if (consultationsMoisPrecedent == 0) {
            evolution = consultationsCeMois > 0 ? 100.0 : 0.0;
        } else {
            evolution =
                    ((double) (consultationsCeMois - consultationsMoisPrecedent)
                            / consultationsMoisPrecedent) * 100;
        }

        return new PatientStatsDTO(
                totalPatients,
                nouveauxCeMois,
                evolution,
                consultationsCeMois
        );
    }
}
