package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActiviteMoisDTO {
    private long consultations;
    private String consultationsProgression;
    private long nouveauxPatients;
    private String nouveauxPatientsProgression;
    private long ordonnances;
    private String ordonnancesProgression;
    private int tauxSatisfaction;
    private String tauxSatisfactionProgression;

}
