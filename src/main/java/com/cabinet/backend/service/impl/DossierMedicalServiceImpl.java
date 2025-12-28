package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.DossierMedicalDetailDTO;
import com.cabinet.backend.dto.DossierMedicalListItemDTO;
import com.cabinet.backend.dto.DossiersStatsDTO;
import com.cabinet.backend.dto.PathologieCountDTO;
import com.cabinet.backend.entity.DossierMedical;
import com.cabinet.backend.mapper.DossierMedicalMapper;
import com.cabinet.backend.repository.ConsultationRepository;
import com.cabinet.backend.repository.DossierMedicalRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.service.DossierMedicalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DossierMedicalServiceImpl implements DossierMedicalService {

    private final DossierMedicalRepository dossierMedicalRepository;
    private final ConsultationRepository consultationRepository;
    private final PatientRepository patientRepository;
    private final DossierMedicalMapper mapper;

    @Override
    public Page<DossierMedicalListItemDTO> getAllDossiers(UUID cabinetId, int page, int size, Sort sort) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DossierMedical> pageResult;
        if (sort != null && !sort.isEmpty() && sort.getOrderFor("dernierVisite") != null && sort.getOrderFor("dernierVisite").isDescending()) {
            pageResult = dossierMedicalRepository.findAllOrderByDernierVisite(cabinetId, pageable);
        } else {
            pageResult = dossierMedicalRepository.findByPatientCabinetId(cabinetId, PageRequest.of(page, size, sort == null ? Sort.unsorted() : sort));
        }
        List<DossierMedicalListItemDTO> items = pageResult.getContent().stream()
                .map(mapper::toListItem)
                .collect(Collectors.toList());
        return new PageImpl<>(items, pageResult.getPageable(), pageResult.getTotalElements());
    }

    @Override
    public List<DossierMedicalListItemDTO> searchDossiers(UUID cabinetId, String query) {
        if (query == null || query.trim().length() < 2) return List.of();
        String q = query.trim().toLowerCase();
        return dossierMedicalRepository.searchByCabinetIdAndPatient(cabinetId, "%" + q + "%")
                .stream()
                .map(mapper::toListItem)
                .collect(Collectors.toList());
    }

    @Override
    public DossierMedicalDetailDTO getDossierDetail(UUID cabinetId, UUID dossierId) {
        Optional<DossierMedical> opt = dossierMedicalRepository.findByIdDossierAndPatientCabinetId(dossierId, cabinetId);
        if (opt.isEmpty()) return null;
        DossierMedical d = opt.get();
        List<com.cabinet.backend.entity.Consultation> consultations = consultationRepository.findByDossierMedical_IdDossierOrderByDateConsultationDesc(dossierId);
        return mapper.toDetail(d, consultations);
    }

    @Override
    public DossiersStatsDTO getDossiersStats(UUID cabinetId) {
        long total = dossierMedicalRepository.countByPatientCabinetId(cabinetId);
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = now.with(TemporalAdjusters.lastDayOfMonth());
        long nouveaux = dossierMedicalRepository.countByPatientCabinetIdAndDateCreationBetween(cabinetId, startOfMonth, endOfMonth);

        List<Object[]> raw = consultationRepository.topPathologies(cabinetId);
        List<PathologieCountDTO> top = raw.stream()
                .filter(arr -> arr[0] != null)
                .limit(5)
                .map(arr -> PathologieCountDTO.builder().pathologie(arr[0].toString()).count(((Number) arr[1]).longValue()).build())
                .collect(Collectors.toList());

        Map<String, Long> parSexe = new HashMap<>();
        parSexe.put("H", patientRepository.countByCabinetIdAndSexe(cabinetId, "HOMME"));
        parSexe.put("F", patientRepository.countByCabinetIdAndSexe(cabinetId, "FEMME"));

        return DossiersStatsDTO.builder()
                .totalDossiers(total)
                .nouveauxCeMois(nouveaux)
                .topPathologies(top)
                .parSexe(parSexe)
                .build();
    }
}