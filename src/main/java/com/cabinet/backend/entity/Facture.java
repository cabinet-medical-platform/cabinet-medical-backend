package com.cabinet.backend.entity;

import com.cabinet.backend.enums.ModePaiement;
import com.cabinet.backend.enums.StatutFacture;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "factures")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facture {

    @Id
    @GeneratedValue
    private UUID idFacture;

    @OneToOne
    @JoinColumn(name = "consultation_id", unique = true)
    private Consultation consultation;

    @OneToOne
    @JoinColumn(name = "rendez_vous_id", unique = true)
    private RendezVous rendezVous;

    @Column(nullable = false)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private ModePaiement modePaiement;

    @Enumerated(EnumType.STRING)
    private StatutFacture statut;

    @Temporal(TemporalType.DATE)
    private Date dateFacture;
}
