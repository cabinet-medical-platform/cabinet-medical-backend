package com.cabinet.backend.controller;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.service.RendezVousService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/secretaire/rdv")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class RendezVousController {

    private final RendezVousService rendezVousService;

    // ===================== CREATE =====================
    @PostMapping
    public ResponseEntity<RendezVous> create(
            @RequestBody @Valid CreateRendezVousRequest request
    ) {
        return ResponseEntity.ok(
                rendezVousService.createPatientAndRdv(request)
        );
    }

    // ===================== WORKFLOW =====================

    @PutMapping("/{id}/arrive")
    public ResponseEntity<Void> arrive(@PathVariable UUID id) {
        rendezVousService.patientArrive(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<Void> start(@PathVariable UUID id) {
        rendezVousService.startConsultation(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/end")
    public ResponseEntity<Void> end(@PathVariable UUID id) {
        rendezVousService.endConsultation(id);
        return ResponseEntity.ok().build();
    }

    // ===================== UPDATE =====================
    @PutMapping("/{id}")
    public ResponseEntity<RendezVous> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateRendezVousRequest request
    ) {
        return ResponseEntity.ok(
                rendezVousService.update(id, request)
        );
    }

    // ===================== DELETE =====================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        rendezVousService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
