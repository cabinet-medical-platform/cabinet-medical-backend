package com.cabinet.backend.controller;

import com.cabinet.backend.dto.FactureDTO;
import com.cabinet.backend.service.FactureService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/factures")
public class FactureController {

    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    @PostMapping
    public FactureDTO createFacture(@RequestBody FactureDTO dto) {
        return factureService.createFacture(dto); 
    }

    @GetMapping
    public List<FactureDTO> getAllFactures() {
        return factureService.getAllFactures(); 
    }

    @GetMapping("/{id}")
    public FactureDTO getFacture(@PathVariable UUID id) {
        return factureService.getFactureById(id); 
    }

    @GetMapping("/search")
    public List<FactureDTO> getFacturesByCIN(@RequestParam String cin) {
        return factureService.getFacturesByPatientCIN(cin); 
    }
}
