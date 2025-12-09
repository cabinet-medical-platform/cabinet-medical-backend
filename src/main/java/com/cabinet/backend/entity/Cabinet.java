package com.cabinet.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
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
    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false, updatable = false)
    private Date dateCreation;

    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateModification;

    @Column(nullable = false)
    private Boolean actif;

    @OneToMany(mappedBy = "cabinet")
    private List<Utilisateur> utilisateurs;

    @OneToMany(mappedBy = "cabinet")
    private List<Patient> patients;

    @PrePersist
    void prePersist() {
        if (actif == null) actif = true;
    }
}
