package com.cabinet.backend.service;

import com.cabinet.backend.dto.PatientDto;
import java.util.List;
import java.util.UUID;

public interface PatientService {

    List<PatientDto> getAllPatients();

    PatientDto getPatientById(UUID id);

    PatientDto createPatient(PatientDto dto);

    PatientDto updatePatient(UUID id, PatientDto dto);

    void deletePatient(UUID id);  // ✅ Doit correspondre à l'implémentation
}