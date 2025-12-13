package com.cabinet.backend.controller;
import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousDashboardDTO;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.service.RendezVousService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rendezvous")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class RendezVousController {

    private final RendezVousService service;

    @PostMapping
    public ResponseEntity<RendezVous> create(
            @RequestBody CreateRendezVousRequest request
    ) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping("/dashboard")
    public List<RendezVousDashboardDTO> dashboard() {
        return service.getDashboard();
    }

    @PutMapping("/{id}")
    public ResponseEntity<RendezVous> update(
            @PathVariable UUID id,
            @RequestBody UpdateRendezVousRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
