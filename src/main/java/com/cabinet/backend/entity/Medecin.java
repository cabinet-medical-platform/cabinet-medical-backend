package com.cabinet.backend.entity;

import jakarta.persistence.*;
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

    @OneToOne(optional = false)
    @JoinColumn(name = "cabinet_id", unique = true, nullable = false)
    private Cabinet cabinet;

    public void consulterPatient() {}
    public void enregistrerConsultation() {}
    public void creerOrdonnance() {}
}
