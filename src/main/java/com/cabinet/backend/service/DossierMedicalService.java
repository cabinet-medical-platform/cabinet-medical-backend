package com.cabinet.backend.service;

import com.cabinet.backend.dto.DossierMedicalDetailDTO;
import com.cabinet.backend.dto.DossierMedicalListItemDTO;
import com.cabinet.backend.dto.DossiersStatsDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface DossierMedicalService {
    Page<DossierMedicalListItemDTO> getAllDossiers(UUID cabinetId, int page, int size, Sort sort);
    List<DossierMedicalListItemDTO> searchDossiers(UUID cabinetId, String query);
    DossierMedicalDetailDTO getDossierDetail(UUID cabinetId, UUID dossierId);
    DossiersStatsDTO getDossiersStats(UUID cabinetId);
}

