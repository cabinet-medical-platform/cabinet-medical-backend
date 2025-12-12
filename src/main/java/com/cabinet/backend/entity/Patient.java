package com.cabinet.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue
    private UUID id;

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String cin;

    @Temporal(TemporalType.DATE)
    private Date dateNaissance;

    private String sexe;

    private String typeMutuelle;

    private String tel;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cabinet_id")
    @NotNull
    private Cabinet cabinet;

    @OneToOne(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
    private DossierMedical dossierMedical;

    @OneToMany(mappedBy = "patient")
    private List<RendezVous> rendezVous;

    
    public java.util.UUID getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getCin() { return cin; }
    public DossierMedical getDossierMedical() { return dossierMedical; }
    public java.util.Date getDateNaissance() { return dateNaissance; }
    public String getTel() { return tel; }
}
