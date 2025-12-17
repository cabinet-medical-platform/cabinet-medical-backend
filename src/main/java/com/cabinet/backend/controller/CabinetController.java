package com.cabinet.backend.controller;

import com.cabinet.backend.dto.CreateCabinetDto;
import com.cabinet.backend.service.CabinetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cabinets")
@CrossOrigin(origins = "http://localhost:3000")
public class CabinetController {

    private final CabinetService cabinetService;

    public CabinetController(CabinetService cabinetService) {
        this.cabinetService = cabinetService;
    }

    @PostMapping
    public ResponseEntity<Void> createCabinet(
            @RequestBody @Valid CreateCabinetDto dto
    ) {
        cabinetService.createCabinet(dto, null);
        return ResponseEntity.ok().build();
    }
}