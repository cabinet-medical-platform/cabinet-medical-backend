package com.cabinet.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCabinetDto {

    @NotBlank
    private String nom;

    private String siege;

    private String specialite;
}
