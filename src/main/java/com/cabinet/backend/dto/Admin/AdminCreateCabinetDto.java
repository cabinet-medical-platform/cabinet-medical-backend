package com.cabinet.backend.dto.Admin;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminCreateCabinetDto {

    @NotBlank
    private String nom;

    private String specialite;
    private String siege;
    private String logo;
}
