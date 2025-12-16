package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.PatientDTO;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.mapper.PatientMapper;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.service.PatientService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository repository;
    private final PatientMapper mapper;

    public PatientServiceImpl(PatientRepository repository, PatientMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<PatientDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public PatientDTO getById(UUID id) {
        Patient p = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));
        return mapper.toDto(p);
    }

    @Override
    public PatientDTO add(PatientDTO dto) {
        Patient entity = mapper.toEntity(dto);
        repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public PatientDTO update(UUID id, PatientDTO dto) {
        Patient entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable"));

        mapper.updateEntity(dto, entity);
        repository.save(entity);

        return mapper.toDto(entity);
    }

    @Override
    public void delete(UUID id) {
        repository.deleteById(id);
    }
}
