package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDTO {
    private UUID id;
    private String nom;
    private String cin;
    private String dernierVisite;
    private String condition;
    private UUID dossierMedicalId;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getDernierVisite() { return dernierVisite; }
    public void setDernierVisite(String dernierVisite) { this.dernierVisite = dernierVisite; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public UUID getDossierMedicalId() { return dossierMedicalId; }
    public void setDossierMedicalId(UUID dossierMedicalId) { this.dossierMedicalId = dossierMedicalId; }
}
