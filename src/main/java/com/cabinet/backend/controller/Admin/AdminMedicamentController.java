package com.cabinet.backend.controller.Admin;

import com.cabinet.backend.dto.Admin.AdminCreateMedicamentDto;
import com.cabinet.backend.dto.Admin.AdminMedicamentDto;
import com.cabinet.backend.dto.Admin.AdminUpdateMedicamentDto;
import com.cabinet.backend.service.Admin.AdminMedicamentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/medicaments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AdminMedicamentController {

    private final AdminMedicamentService service;

    @GetMapping
    public List<AdminMedicamentDto> getAll() {
        return service.getAll();
    }

    @PostMapping
    public AdminMedicamentDto create(@RequestBody @Valid AdminCreateMedicamentDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public AdminMedicamentDto update(
            @PathVariable UUID id,
            @RequestBody AdminUpdateMedicamentDto dto
    ) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
