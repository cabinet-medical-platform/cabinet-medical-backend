package com.cabinet.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "cabinets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cabinet {

    @Id
    @GeneratedValue
    private UUID id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String nom;

    private String logo;

    private String specialite;

    private String siege;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDate dateCreation;

    @UpdateTimestamp
    private LocalDate dateModification;

    // 🔥 NOUVELLE DATE
    @Column(nullable = false)
    private LocalDate dateDebutAbonnement;

    @Column(nullable = false)
    private Boolean actif;

    /* =========================================================
       🔴 CORRECTION UNIQUE ET OBLIGATOIRE
       AVANT : @OneToOne(mappedBy = "cabinet", optional = false)
       APRÈS : relation OPTIONNELLE (SAFE)
       ========================================================= */
    @OneToOne(mappedBy = "cabinet")
    private Medecin medecin;

    @OneToMany(mappedBy = "cabinet")
    private List<Secretaire> secretaires;

    @OneToMany(mappedBy = "cabinet")
    private List<Patient> patients;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    private Administrateur adminCreateur;

    @PrePersist
    void prePersist() {
        if (actif == null) actif = true;
    }
}
