package com.cabinet.backend.controller;

import com.cabinet.backend.dto.CreatePatientRequest;
import com.cabinet.backend.dto.PatientLookupDTO;
import com.cabinet.backend.dto.PatientResponseDTO;
import com.cabinet.backend.dto.PatientStatsDTO;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "http://localhost:3000")
public class PatientController {

    /* ===============================
       DEPENDENCIES
       =============================== */

    @Autowired
    private PatientService patientService;

    @Autowired
    private PatientRepository patientRepository;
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
    /* ===============================
       PATIENTS (LISTE)
       =============================== */

    // GET http://localhost:8080/api/patients
    @GetMapping
    public List<PatientResponseDTO> getAll() {
        return patientService.getAll();
    }

    // GET http://localhost:8080/api/patients/{id}
    @GetMapping("/{id}")
    public PatientResponseDTO getById(@PathVariable UUID id) {
        return patientService.getById(id);
    }

    /* ===============================
       LOOKUP PATIENT PAR CIN (RDV)
       =============================== */

    // GET http://localhost:8080/api/patients/by-cin/{cin}
    @GetMapping("/by-cin/{cin}")
    public PatientLookupDTO getByCin(@PathVariable String cin) {

        Patient patient = patientRepository.findByCin(cin)
                .orElseThrow(() ->
                        new RuntimeException("Patient introuvable"));

        return new PatientLookupDTO(
                patient.getNom(),
                patient.getPrenom(),
                patient.getTel()
        );
    }

    /* ===============================
       CRUD
       =============================== */

    // POST http://localhost:8080/api/patients
    @PostMapping
    public PatientResponseDTO add(
            @RequestBody CreatePatientRequest dto
    ) {
        return patientService.add(dto);
    }

    // PUT http://localhost:8080/api/patients/{id}
    @PutMapping("/{id}")
    public PatientResponseDTO update(
            @PathVariable UUID id,
            @RequestBody CreatePatientRequest dto
    ) {
        return patientService.update(id, dto);
    }

    // DELETE http://localhost:8080/api/patients/{id}
    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        patientService.delete(id);
    }

    /* ===============================
       DASHBOARD
       =============================== */

    // GET http://localhost:8080/api/patients/page?page=0&size=10
    @GetMapping("/page")
    public Page<PatientResponseDTO> getAllPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return patientService.getAll(page, size);
    }

    // GET http://localhost:8080/api/patients/search?q=nom&page=0&size=10
    @GetMapping("/search")
    public Page<PatientResponseDTO> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return patientService.search(q, page, size);
    }

    // GET http://localhost:8080/api/patients/stats
    @GetMapping("/stats")
    public PatientStatsDTO getStats() {
        return patientService.getStats();
    }
}
