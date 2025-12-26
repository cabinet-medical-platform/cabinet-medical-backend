package com.cabinet.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "secretaires")
@Data
public class Secretaire extends Utilisateur {
    @ManyToOne(optional = false)
    @JoinColumn(name = "cabinet_id", nullable = false)
    private Cabinet cabinet;

    public void prendreRendezVous() {}
    public void modifierRendezVous() {}
    public void annulerRendezVous() {}
}
