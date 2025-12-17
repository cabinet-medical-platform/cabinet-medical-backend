package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CabinetDashboardDto {

    private UUID id;
    private String nom;
    private String specialite;
    private String siege;
    private Boolean actif;
}
