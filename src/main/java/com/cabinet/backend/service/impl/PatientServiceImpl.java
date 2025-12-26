package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.PatientDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.mapper.PatientMapper;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;
    private final PatientMapper patientMapper;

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