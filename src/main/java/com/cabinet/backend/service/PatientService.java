package com.cabinet.backend.service;

import com.cabinet.backend.dto.CreatePatientRequest;
import com.cabinet.backend.dto.PatientDto;
import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.dto.PatientStatsMedecinDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface PatientService {

    /* ===============================
       PATIENTS
       =============================== */

    List<PatientResponseDTO> getAll();

    Page<PatientResponseDTO> getAll(int page, int size);

    PatientResponseDTO getById(UUID id);

    // ✅ DTO d’entrée
    PatientResponseDTO add(CreatePatientRequest dto);

    // ✅ DTO d’entrée
    PatientResponseDTO update(UUID id, CreatePatientRequest dto);

    void delete(UUID id);

    Page<PatientResponseDTO> search(String q, int page, int size);

    /* ===============================
       DASHBOARD
       =============================== */

    PatientStatsDTO getStats();
    List<PatientDto> getAllMedecin();
    PatientDto getByIdMedecin(UUID id);
    PatientDto addMedecin(PatientDto dto);
    PatientDto updateMedecin(UUID id, PatientDto dto);
    void deleteMedecin(UUID id);
    List<PatientDto> searchPatientsMedecin(String query);
    PatientStatsMedecinDTO getPatientStats();
}
