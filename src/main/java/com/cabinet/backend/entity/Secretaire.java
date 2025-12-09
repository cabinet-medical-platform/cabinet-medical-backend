package com.cabinet.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "secretaires")
@Data
public class Secretaire extends Utilisateur {
    public void prendreRendezVous() {}
    public void modifierRendezVous() {}
    public void annulerRendezVous() {}
}
