package com.cabinet.backend.dto.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminCreateMedicamentDto {
    @NotBlank
    private String nom;
}
