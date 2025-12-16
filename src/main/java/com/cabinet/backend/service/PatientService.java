package com.cabinet.backend.service;


import com.cabinet.backend.dto.PatientDTO;


import java.util.List;
import java.util.UUID;

public interface PatientService {
    List<PatientDTO> getAll();
    PatientDTO getById(UUID id);
    PatientDTO add(PatientDTO dto);
    PatientDTO update(UUID id, PatientDTO dto);
    void delete(UUID id);
}
