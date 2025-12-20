package com.cabinet.backend.controller;

import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.service.PatientService;
import org.springframework.data.domain.Page;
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

    /* ===============================
       PATIENTS (LISTE)
       =============================== */

    // ✅ GET ALL PATIENTS
    // GET http://localhost:8080/api/patients
    @GetMapping
    public List<PatientResponseDTO> getAll() {
        return service.getAll();
    }

    // ✅ GET PATIENT BY ID
    // GET http://localhost:8080/api/patients/{id}
    @GetMapping("/{id}")
    public PatientResponseDTO getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    /* ===============================
       CRUD
       =============================== */

    // ✅ CREATE PATIENT
    // POST http://localhost:8080/api/patients
    @PostMapping
    public PatientResponseDTO add(
            @RequestBody PatientResponseDTO dto
    ) {
        return service.add(dto);
    }

    // ✅ UPDATE PATIENT
    // PUT http://localhost:8080/api/patients/{id}
    @PutMapping("/{id}")
    public PatientResponseDTO update(
            @PathVariable UUID id,
            @RequestBody PatientResponseDTO dto
    ) {
        return service.update(id, dto);
    }

    // ✅ DELETE PATIENT
    // DELETE http://localhost:8080/api/patients/{id}
    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    /* ===============================
       DASHBOARD
       =============================== */

    // ✅ PAGINATION
    // GET http://localhost:8080/api/patients/page?page=0&size=10
    @GetMapping("/page")
    public Page<PatientResponseDTO> getAllPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.getAll(page, size);
    }

    // ✅ SEARCH
    // GET http://localhost:8080/api/patients/search?q=nom&page=0&size=10
    @GetMapping("/search")
    public Page<PatientResponseDTO> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.search(q, page, size);
    }

    // ✅ STATS
    // GET http://localhost:8080/api/patients/stats
    @GetMapping("/stats")
    public PatientStatsDTO getStats() {
        return service.getStats();
    }
}
