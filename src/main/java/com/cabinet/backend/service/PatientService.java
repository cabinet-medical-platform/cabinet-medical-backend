package com.cabinet.backend.service;


import com.cabinet.backend.dto.PatientDto;

import java.util.List;
import java.util.UUID;

public interface PatientService {
    List<PatientDto> getAll();
    PatientDto getById(UUID id);
    PatientDto add(PatientDto dto);
    PatientDto update(UUID id, PatientDto dto);
    void delete(UUID id);
}
