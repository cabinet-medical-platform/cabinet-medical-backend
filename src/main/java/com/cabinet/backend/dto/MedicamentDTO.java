package com.cabinet.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicamentDTO {
    private UUID id;
    
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
    
    private String description;
}
