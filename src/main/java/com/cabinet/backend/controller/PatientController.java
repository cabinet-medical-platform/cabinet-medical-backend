package com.cabinet.backend.controller;



import com.cabinet.backend.dto.PatientDTO;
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
    public List<PatientDTO> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public PatientDTO getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PostMapping
    public PatientDTO add(@RequestBody PatientDTO dto) {
        return service.add(dto);
    }

    @PutMapping("/{id}")
    public PatientDTO update(@PathVariable UUID id, @RequestBody PatientDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
