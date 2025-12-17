package com.cabinet.backend.controller;

import com.cabinet.backend.dto.PatientDto;
import com.cabinet.backend.service.PatientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "http://localhost:3000")
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @GetMapping
    public List<PatientDto> getAll() {
        return service.getAllPatients();  // ✅ Bon nom
    }

    @GetMapping("/{id}")
    public PatientDto getById(@PathVariable UUID id) {
        return service.getPatientById(id);  // ✅ Bon nom
    }

    @PostMapping
    public PatientDto add(@RequestBody PatientDto dto) {
        return service.createPatient(dto);  // ✅ Bon nom
    }

    @PutMapping("/{id}")
    public PatientDto update(@PathVariable UUID id, @RequestBody PatientDto dto) {
        return service.updatePatient(id, dto);  // ✅ Bon nom
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deletePatient(id);  // ✅ Bon nom
        return ResponseEntity.ok().build();
    }
}