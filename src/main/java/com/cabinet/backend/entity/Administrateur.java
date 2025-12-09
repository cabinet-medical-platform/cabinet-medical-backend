package com.cabinet.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "administrateurs")
@Data
public class Administrateur extends Utilisateur {
    public void creerCabinet() {}
    public void modifierCabinet() {}
    public void supprimerCabinet() {}
    public void creerUtilisateur() {}
    public void supprimerUtilisateur() {}
}
