package com.cabinet.backend.controller;



import com.cabinet.backend.dto.PatientDto;
import com.cabinet.backend.service.PatientService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @GetMapping
    public List<PatientDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public PatientDto getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    public PatientDto add(@RequestBody PatientDto dto) {
        return service.add(dto);
    }

    @PutMapping("/{id}")
    public PatientDto update(@PathVariable UUID id, @RequestBody PatientDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
