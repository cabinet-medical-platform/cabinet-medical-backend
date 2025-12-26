package com.cabinet.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "medicaments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicament {

    @Id
    @GeneratedValue
    private UUID id;

    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToMany(mappedBy = "medicaments")
    private List<Ordonnance> ordonnances;
}
