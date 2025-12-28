package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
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
    long countByMedecinIdAndDateConsultation(UUID medecinId, LocalDate dateConsultation);
    List<Consultation> findByMedecinIdAndDateConsultation(UUID medecinId, LocalDate dateConsultation);
    long countByMedecinIdAndDateConsultationBetween(UUID medecinId, LocalDate start, LocalDate end);
    List<Consultation> findByMedecinIdOrderByDateConsultationDesc(UUID medecinId);

    List<Consultation> findByDossierMedical_IdDossierOrderByDateConsultationDesc(UUID dossierId);

    @Query("SELECT c.diagnostic, COUNT(c) FROM Consultation c " +
            "WHERE c.dossierMedical.patient.cabinet.id = :cabinetId " +
            "AND c.diagnostic IS NOT NULL GROUP BY c.diagnostic ORDER BY COUNT(c) DESC")
    List<Object[]> topPathologies(@Param("cabinetId") UUID cabinetId);
}
