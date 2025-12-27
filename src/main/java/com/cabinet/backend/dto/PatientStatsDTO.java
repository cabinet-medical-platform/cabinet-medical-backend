package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PatientStatsDTO {

    private long totalPatients;
    private long nouveauxCeMois;
    private double evolutionPourcentage;
    private long consultationsCeMois;
}
