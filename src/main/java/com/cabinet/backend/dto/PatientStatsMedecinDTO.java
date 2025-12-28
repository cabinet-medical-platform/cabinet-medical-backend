package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientStatsMedecinDTO {
    private long totalPatients;
    private long nouveauxPatientsMois;
    private double croissance;
    private Map<String, Long> repartitionGenre;
}