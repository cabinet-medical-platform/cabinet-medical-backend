package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlerteDto {
    private String cabinetNom;
    private String message;
    private String type; // "URGENT", "WARNING", "INFO"
}