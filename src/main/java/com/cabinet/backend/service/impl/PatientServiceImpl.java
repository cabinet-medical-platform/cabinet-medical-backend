package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.PatientDto;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.mapper.PatientMapper;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.service.PatientService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;  // ✅ Injecter le mapper

    public PatientServiceImpl(
            PatientRepository patientRepository,
            PatientMapper patientMapper  // ✅ Ajouter dans le constructeur
    ) {
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
    }

    @Override
    public List<PatientDto> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(patientMapper::toDto)  // ✅ Utiliser l'instance
                .collect(Collectors.toList());
    }

    @Override
    public PatientDto getPatientById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé"));
        return patientMapper.toDto(patient);  // ✅ Utiliser l'instance
    }

    @Override
    public PatientDto createPatient(PatientDto dto) {
        Patient patient = patientMapper.toEntity(dto);  // ✅ Utiliser l'instance
        Patient saved = patientRepository.save(patient);
        return patientMapper.toDto(saved);  // ✅ Utiliser l'instance
    }

    @Override
    public PatientDto updatePatient(UUID id, PatientDto dto) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient non trouvé"));
        patientMapper.updateEntity(dto, patient);  // ✅ Utiliser l'instance
        Patient updated = patientRepository.save(patient);
        return patientMapper.toDto(updated);  // ✅ Utiliser l'instance
    }

    @Override
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
}