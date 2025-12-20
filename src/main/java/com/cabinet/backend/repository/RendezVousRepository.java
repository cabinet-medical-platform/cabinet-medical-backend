package com.cabinet.backend.repository;

import com.cabinet.backend.dto.RendezVousDashboardDTO;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface RendezVousRepository extends JpaRepository<RendezVous, UUID> {

    /* ==================================================
       1️⃣ RDV DU JOUR + FUTURS (PLANIFIE / CONFIRMEE)
       ================================================== */
    @Query("""
        SELECT new com.cabinet.backend.dto.RendezVousDashboardDTO(
            r.idRendezVous,
            r.dateRV,
            r.heureRdv,
            p.nom,
            p.prenom,
            p.cin,
            r.motif,
            r.statut
        )
        FROM RendezVous r
        JOIN r.patient p
        WHERE r.dateRV >= :date
          AND r.statut IN (
              com.cabinet.backend.enums.StatutRdv.PLANIFIE,
              com.cabinet.backend.enums.StatutRdv.CONFIRMEE
          )
        ORDER BY r.dateRV, r.heureRdv
    """)
    List<RendezVousDashboardDTO> findRdvDuJourEtFuturs(
            @Param("date") LocalDate date
    );

    /* ==================================================
       2️⃣ SALLE D’ATTENTE (EN_ATTENTE)
       ================================================== */
    @Query("""
        SELECT new com.cabinet.backend.dto.RendezVousDashboardDTO(
            r.idRendezVous,
            r.dateRV,
            r.heureRdv,
            p.nom,
            p.prenom,
            p.cin,
            r.motif,
            r.statut
        )
        FROM RendezVous r
        JOIN r.patient p
        WHERE r.statut = com.cabinet.backend.enums.StatutRdv.EN_ATTENTE
        ORDER BY r.heureRdv
    """)
    List<RendezVousDashboardDTO> findSalleAttente();

    /* ==================================================
       3️⃣ PATIENT EN CONSULTATION (EN_CONSULTATION)
       ================================================== */
    @Query("""
        SELECT new com.cabinet.backend.dto.RendezVousDashboardDTO(
            r.idRendezVous,
            r.dateRV,
            r.heureRdv,
            p.nom,
            p.prenom,
            p.cin,
            r.motif,
            r.statut
        )
        FROM RendezVous r
        JOIN r.patient p
        WHERE r.statut = com.cabinet.backend.enums.StatutRdv.EN_CONSULTATION
        ORDER BY r.heureRdv
    """)
    List<RendezVousDashboardDTO> findPatientEnConsultation();

    /* ==================================================
       4️⃣ COMPTEURS SIMPLES
       ================================================== */
    long countByStatut(StatutRdv statut);

    /* ==================================================
       5️⃣ CONFLIT HORAIRE (CRÉATION)
       ================================================== */
    @Query("""
        SELECT COUNT(r)
        FROM RendezVous r
        WHERE r.dateRV = :date
          AND :heureDebut < r.heureRdv
          AND :heureFin > r.heureRdv
    """)
    long countConflits(
            @Param("date") LocalDate date,
            @Param("heureDebut") LocalTime heureDebut,
            @Param("heureFin") LocalTime heureFin
    );

    /* ==================================================
       6️⃣ CONFLIT HORAIRE (UPDATE – EXCLURE RDV COURANT)
       ================================================== */
    @Query("""
        SELECT COUNT(r)
        FROM RendezVous r
        WHERE r.dateRV = :date
          AND r.idRendezVous <> :rdvId
          AND :heureDebut < r.heureRdv
          AND :heureFin > r.heureRdv
    """)
    long countConflitsExcludingSelf(
            @Param("rdvId") UUID rdvId,
            @Param("date") LocalDate date,
            @Param("heureDebut") LocalTime heureDebut,
            @Param("heureFin") LocalTime heureFin
    );

    /* ==================================================
       7️⃣ CONSULTATIONS REALISÉES (STATS PATIENTS)
       ================================================== */
    @Query("""
        SELECT COUNT(r)
        FROM RendezVous r
        WHERE r.cabinet.id = :cabinetId
          AND r.statut = com.cabinet.backend.enums.StatutRdv.REALISEE
          AND r.dateRV BETWEEN :start AND :end
    """)
    long countConsultationsBetween(
            @Param("cabinetId") UUID cabinetId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );
}
