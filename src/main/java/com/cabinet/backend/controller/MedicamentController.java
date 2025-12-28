package com.cabinet.backend.controller;

import com.cabinet.backend.dto.MedicamentDTO;
import com.cabinet.backend.service.MedicamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/medecin/medicaments")
@RequiredArgsConstructor
@CrossOrigin("*")
public class MedicamentController {

    private final MedicamentService service;

    @GetMapping
    public ResponseEntity<Page<MedicamentDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getAllMedicaments(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<MedicamentDTO>> search(
            @RequestParam("query") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.searchMedicaments(query, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicamentDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getMedicamentById(id));
    }

    @PostMapping
    public ResponseEntity<MedicamentDTO> create(@Valid @RequestBody MedicamentDTO dto) {
        return ResponseEntity.ok(service.addMedicament(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicamentDTO> update(@PathVariable UUID id, @Valid @RequestBody MedicamentDTO dto) {
        return ResponseEntity.ok(service.updateMedicament(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteMedicament(id);
        return ResponseEntity.noContent().build();
    }
}
