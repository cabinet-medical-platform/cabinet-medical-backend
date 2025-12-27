package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {

    /* ==================================================
       🔍 DERNIÈRE CONSULTATION RÉALISÉE D’UN PATIENT
       ➜ basée UNIQUEMENT sur le RDV
       ================================================== */
    @Query("""
        SELECT c
        FROM Consultation c
        JOIN c.rendezVous r
        WHERE r.patient.id = :patientId
          AND r.statut = :statut
        ORDER BY c.dateConsultation DESC
    """)
    Optional<Consultation> findDerniereConsultationRealisee(
            @Param("patientId") UUID patientId,
            @Param("statut") StatutRdv statut
    );

    /* ==================================================
       ⏳ CONSULTATIONS LIÉES À DES RDV RÉALISÉS
       ➜ la vérification facture se fait ailleurs
       ================================================== */
    @Query("""
        SELECT c
        FROM Consultation c
        JOIN c.rendezVous r
        WHERE r.statut = com.cabinet.backend.enums.StatutRdv.REALISEE
        ORDER BY c.dateConsultation DESC
    """)
    List<Consultation> findConsultationsLieesARdvRealises();

    /* ==================================================
       📊 STATISTIQUE — NOMBRE DE CONSULTATIONS RÉALISÉES
       ================================================== */
    @Query("""
        SELECT COUNT(c)
        FROM Consultation c
        JOIN c.rendezVous r
        WHERE r.statut = com.cabinet.backend.enums.StatutRdv.REALISEE
    """)
    long countConsultationsRealisees();
}
