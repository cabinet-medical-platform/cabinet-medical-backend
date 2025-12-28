package com.cabinet.backend.controller.Admin;

import com.cabinet.backend.dto.Admin.*;
import com.cabinet.backend.service.Admin.AdminMedecinService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/medecins")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AdminMedecinController {

    private final AdminMedecinService service;

    /* ===============================
       📋 LISTE DES MÉDECINS
       =============================== */
    @GetMapping
    public ResponseEntity<List<AdminMedecinDto>> getAll() {
        return ResponseEntity.ok(service.getAllMedecins());
    }

    /* ===============================
       ➕ CRÉER MÉDECIN
       =============================== */
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody AdminCreateMedecinDto dto) {
        service.createMedecin(dto);
        return ResponseEntity.status(201).build();
    }

    /* ===============================
       ✏️ MODIFIER MÉDECIN
       =============================== */
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @RequestBody AdminUpdateMedecinDto dto
    ) {
        service.updateMedecin(id, dto);
        return ResponseEntity.noContent().build();
    }

    /* ===============================
       🗑️ SUPPRIMER MÉDECIN
       =============================== */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteMedecin(id);
        return ResponseEntity.noContent().build();
    }

    /* ===============================
       🏥 CABINETS DISPONIBLES
       =============================== */
    @GetMapping("/cabinets-disponibles")
    public ResponseEntity<List<AdminCabinetSimpleDto>> cabinetsDisponibles() {
        return ResponseEntity.ok(service.getCabinetsDisponibles());
    }
}
