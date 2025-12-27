package com.cabinet.backend.controller;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousGestionDTO;
import com.cabinet.backend.dto.RendezVousStatsDTO;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.mapper.RendezVousGestionMapper;
import com.cabinet.backend.service.RendezVousGestionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/gestion-rendezvous")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class RendezVousGestionController {

    private final RendezVousGestionService service;

    /* =========================
       LISTE PAR DATE
       ========================= */
    @GetMapping
    public List<RendezVousGestionDTO> getByDate(
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return service.getRendezVousByDate(date)
                .stream()
                .map(RendezVousGestionMapper::toDTO)
                .toList();
    }

    /* =========================
       AJOUTER RENDEZ-VOUS
       ========================= */
    @PostMapping
    public RendezVousGestionDTO ajouter(
            @Valid @RequestBody CreateRendezVousRequest req
    ) {
        return RendezVousGestionMapper.toDTO(
                service.ajouterRendezVous(req)
        );
    }

    /* =========================
       MODIFIER RENDEZ-VOUS
       ========================= */
    @PutMapping("/{id}")
    public RendezVousGestionDTO modifier(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateRendezVousRequest req
    ) {
        return RendezVousGestionMapper.toDTO(
                service.modifierRendezVous(id, req)
        );
    }

    /* =========================
       SUPPRIMER RENDEZ-VOUS
       ========================= */
    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable UUID id) {
        service.supprimerRendezVous(id);
    }

    /* =========================
       ANNULER
       ========================= */
    @PutMapping("/{id}/annuler")
    public RendezVousGestionDTO annuler(@PathVariable UUID id) {
        return RendezVousGestionMapper.toDTO(
                service.annuler(id)
        );
    }

    /* =========================
       REPORTER DATE + HEURE
       ========================= */
    @PutMapping("/{id}/reporter")
    public RendezVousGestionDTO reporter(
            @PathVariable UUID id,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam("heure")
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime heure
    ) {
        return RendezVousGestionMapper.toDTO(
                service.reporter(id, date, heure)
        );
    }

    /* =========================
       CHANGER STATUT
       ========================= */
    @PutMapping("/{id}/statut")
    public RendezVousGestionDTO changerStatut(
            @PathVariable UUID id,
            @RequestParam("statut") StatutRdv statut
    ) {
        return RendezVousGestionMapper.toDTO(
                service.changerStatut(id, statut)
        );
    }

    /* =========================
       STATISTIQUES
       ========================= */
    @GetMapping("/stats")
    public RendezVousStatsDTO stats() {
        return service.getStatistiques();
    }
}
