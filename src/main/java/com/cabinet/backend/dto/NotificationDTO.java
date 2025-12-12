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
public class NotificationDTO {
    private UUID id;
    private String message;
    private String type;
    private String patientNom;
    private String dateNotification;
    private String tempsEcoule;
    private boolean lue;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPatientNom() { return patientNom; }
    public void setPatientNom(String patientNom) { this.patientNom = patientNom; }
    public String getDateNotification() { return dateNotification; }
    public void setDateNotification(String dateNotification) { this.dateNotification = dateNotification; }
    public String getTempsEcoule() { return tempsEcoule; }
    public void setTempsEcoule(String tempsEcoule) { this.tempsEcoule = tempsEcoule; }
    public boolean isLue() { return lue; }
    public void setLue(boolean lue) { this.lue = lue; }
}
