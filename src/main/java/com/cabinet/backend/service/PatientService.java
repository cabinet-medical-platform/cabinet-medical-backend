package com.cabinet.backend.service;

import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface PatientService {

    /* ===============================
       PATIENTS
       =============================== */

    // 🔹 Liste simple (sans cabinetId → backend only)
    List<PatientResponseDTO> getAll();

    // 🔹 Pagination
    Page<PatientResponseDTO> getAll(int page, int size);

    // 🔹 Get by id
    PatientResponseDTO getById(UUID id);

    // 🔹 Create patient (cabinet pris depuis la DB)
    PatientResponseDTO add(PatientResponseDTO dto);

    // 🔹 Update
    PatientResponseDTO update(UUID id, PatientResponseDTO dto);

    // 🔹 Delete
    void delete(UUID id);

    // 🔹 Recherche
    Page<PatientResponseDTO> search(String q, int page, int size);

    /* ===============================
       DASHBOARD
       =============================== */

    // 🔹 Statistiques patients
    PatientStatsDTO getStats();
}
