package com.cabinet.backend.controller;

import com.cabinet.backend.dto.CreateSecretaireDTO;
import com.cabinet.backend.dto.SecretaireDTO;
import com.cabinet.backend.dto.UpdateSecretaireDTO;
import com.cabinet.backend.service.SecretaireService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/medecin/secretaires")
@RequiredArgsConstructor
@CrossOrigin("*")
@PreAuthorize("hasAuthority('MEDECIN')")
public class SecretaireController {

    private final SecretaireService service;

    @GetMapping
    public ResponseEntity<Page<SecretaireDTO>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.getAllSecretaires(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SecretaireDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getSecretaireById(id));
    }

    @PostMapping
    public ResponseEntity<SecretaireDTO> create(@Valid @RequestBody CreateSecretaireDTO dto) {
        return ResponseEntity.ok(service.createSecretaire(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SecretaireDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateSecretaireDTO dto) {
        return ResponseEntity.ok(service.updateSecretaire(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteSecretaire(id);
        return ResponseEntity.noContent().build();
    }
}
