package com.cabinet.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "medecins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Medecin extends Utilisateur {

    @NotBlank
    private String specialite;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String numeroLicence;

    public void consulterPatient() {}
    public void enregistrerConsultation() {}
    public void creerOrdonnance() {}
}
