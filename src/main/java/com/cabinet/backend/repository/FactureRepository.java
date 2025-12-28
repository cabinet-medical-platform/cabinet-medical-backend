package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Facture;
import com.cabinet.backend.enums.ModePaiement;
import com.cabinet.backend.enums.StatutFacture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FactureRepository extends JpaRepository<Facture, UUID> {

    /* ==================================================
       ❌ ANTI DOUBLE FACTURATION
       ➜ un RDV = une seule facture
       ================================================== */
    @Query("""
        SELECT COUNT(f) > 0
        FROM Facture f
        JOIN f.consultation c
        JOIN c.rendezVous r
        WHERE r.idRendezVous = :rdvId
    """)
    boolean existsFactureByRendezVousId(
            @Param("rdvId") UUID rdvId
    );

    /* ==================================================
       📄 LISTE DES FACTURES
       ================================================== */
    List<Facture> findAllByOrderByDateFactureDesc();

    /* ==================================================
       🔍 RECHERCHE (nom / prénom / CIN)
       ================================================== */
    @Query("""
        SELECT f
        FROM Facture f
        JOIN f.consultation c
        JOIN c.dossierMedical dm
        JOIN dm.patient p
        WHERE LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%'))
           OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%'))
           OR p.cin LIKE CONCAT('%', :q, '%')
        ORDER BY f.dateFacture DESC
    """)
    List<Facture> search(@Param("q") String q);

    /* ==================================================
       💳 FILTRE PAR MODE DE PAIEMENT
       ================================================== */
    List<Facture> findByModePaiement(ModePaiement modePaiement);

    /* ==================================================
       ⏳ FACTURES PAR STATUT
       ================================================== */
    List<Facture> findByStatut(StatutFacture statut);

    /* ==================================================
       📊 DASHBOARD — REVENUS DU MOIS
       ================================================== */
    @Query("""
        SELECT COALESCE(SUM(f.montant), 0)
        FROM Facture f
        WHERE f.statut = com.cabinet.backend.enums.StatutFacture.PAYEE
          AND f.dateFacture BETWEEN :start AND :end
    """)
    BigDecimal sumRevenusDuMois(
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );

    /* ==================================================
       📊 DASHBOARD — COMPTEURS
       ================================================== */
    long countByStatut(StatutFacture statut);

    /* ==================================================
       💳 TOTAL PAIEMENTS CARTE
       ================================================== */
    @Query("""
        SELECT COALESCE(SUM(f.montant), 0)
        FROM Facture f
        WHERE f.statut = com.cabinet.backend.enums.StatutFacture.PAYEE
          AND f.modePaiement = com.cabinet.backend.enums.ModePaiement.CARTE
    """)
    BigDecimal sumPaiementsCarte();

    /* ==================================================
       💵 TOTAL PAIEMENTS ESPÈCES
       ================================================== */
    @Query("""
        SELECT COALESCE(SUM(f.montant), 0)
        FROM Facture f
        WHERE f.statut = com.cabinet.backend.enums.StatutFacture.PAYEE
          AND f.modePaiement = com.cabinet.backend.enums.ModePaiement.ESPECES
    """)
    BigDecimal sumPaiementsEspeces();
}
