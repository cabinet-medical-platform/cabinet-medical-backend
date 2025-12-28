package com.cabinet.backend.controller.Admin;

import com.cabinet.backend.dto.Admin.AdminCabinetDto;
import com.cabinet.backend.service.Admin.AdminCabinetService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/cabinets")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AdminCabinetController {

    private final AdminCabinetService service;

    @GetMapping
    public List<AdminCabinetDto> getAll() {
        return service.getAll();
    }

    @PostMapping(consumes = "multipart/form-data")
    public AdminCabinetDto create(
            @RequestParam String nom,
            @RequestParam(required = false) String specialite,
            @RequestParam(required = false) String siege,
            @RequestParam(required = false) MultipartFile logo
    ) {
        return service.create(nom, specialite, siege, logo);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public AdminCabinetDto update(
            @PathVariable UUID id,
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String specialite,
            @RequestParam(required = false) String siege,
            @RequestParam(required = false) MultipartFile logo
    ) {
        return service.update(id, nom, specialite, siege, logo);
    }

    // 🔥 RÉACTIVATION APRÈS PAIEMENT
    @PostMapping("/{id}/renew")
    public AdminCabinetDto renew(@PathVariable UUID id) {
        return service.renew(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
