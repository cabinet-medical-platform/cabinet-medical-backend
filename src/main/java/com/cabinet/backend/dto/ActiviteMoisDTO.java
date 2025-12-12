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

    public long getConsultations() { return consultations; }
    public void setConsultations(long consultations) { this.consultations = consultations; }
    public String getConsultationsProgression() { return consultationsProgression; }
    public void setConsultationsProgression(String consultationsProgression) { this.consultationsProgression = consultationsProgression; }
    public long getNouveauxPatients() { return nouveauxPatients; }
    public void setNouveauxPatients(long nouveauxPatients) { this.nouveauxPatients = nouveauxPatients; }
    public String getNouveauxPatientsProgression() { return nouveauxPatientsProgression; }
    public void setNouveauxPatientsProgression(String nouveauxPatientsProgression) { this.nouveauxPatientsProgression = nouveauxPatientsProgression; }
    public long getOrdonnances() { return ordonnances; }
    public void setOrdonnances(long ordonnances) { this.ordonnances = ordonnances; }
    public String getOrdonnancesProgression() { return ordonnancesProgression; }
    public void setOrdonnancesProgression(String ordonnancesProgression) { this.ordonnancesProgression = ordonnancesProgression; }
    public int getTauxSatisfaction() { return tauxSatisfaction; }
    public void setTauxSatisfaction(int tauxSatisfaction) { this.tauxSatisfaction = tauxSatisfaction; }
    public String getTauxSatisfactionProgression() { return tauxSatisfactionProgression; }
    public void setTauxSatisfactionProgression(String tauxSatisfactionProgression) { this.tauxSatisfactionProgression = tauxSatisfactionProgression; }
}
