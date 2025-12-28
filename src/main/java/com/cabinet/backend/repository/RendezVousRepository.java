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
        WHERE r.cabinet.id = :cabinetId
          AND r.dateRV >= :date
          AND r.statut IN (
              com.cabinet.backend.enums.StatutRdv.PLANIFIE,
              com.cabinet.backend.enums.StatutRdv.CONFIRMEE
          )
        ORDER BY r.dateRV, r.heureRdv
    """)
    List<RendezVousDashboardDTO> findRdvDuJourEtFuturs(
            @Param("cabinetId") UUID cabinetId,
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
        WHERE r.cabinet.id = :cabinetId
          AND r.statut = com.cabinet.backend.enums.StatutRdv.EN_ATTENTE
        ORDER BY r.heureRdv
    """)
    List<RendezVousDashboardDTO> findSalleAttente(@Param("cabinetId") UUID cabinetId);

    /* ==================================================
       3️⃣ PATIENT EN CONSULTATION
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
        WHERE r.cabinet.id = :cabinetId
          AND r.statut = com.cabinet.backend.enums.StatutRdv.EN_CONSULTATION
        ORDER BY r.heureRdv
    """)
    List<RendezVousDashboardDTO> findPatientEnConsultation(@Param("cabinetId") UUID cabinetId);

    /* ==================================================
       4️⃣ COMPTEURS
       ================================================== */
    long countByCabinetIdAndStatut(UUID cabinetId, StatutRdv statut);

    /* ==================================================
       5️⃣ CONFLIT HORAIRE
       ================================================== */
    @Query("""
        SELECT COUNT(r)
        FROM RendezVous r
        WHERE r.cabinet.id = :cabinetId
          AND r.dateRV = :date
          AND r.heureRdv = :heure
    """)
    long countRdvAtSameTime(
            @Param("cabinetId") UUID cabinetId,
            @Param("date") LocalDate date,
            @Param("heure") LocalTime heure
    );

    @Query("""
        SELECT COUNT(r)
        FROM RendezVous r
        WHERE r.dateRV = :date
          AND r.heureRdv = :heure
          AND r.idRendezVous <> :rdvId
    """)
    long countRdvAtSameTimeExcludingSelf(
            @Param("rdvId") UUID rdvId,
            @Param("date") LocalDate date,
            @Param("heure") LocalTime heure
    );

    /* ==================================================
       6️⃣ STATUT PRINCIPAL DU PATIENT
       ================================================== */
    @Query("""
        SELECT r.statut
        FROM RendezVous r
        WHERE r.patient.id = :patientId
        ORDER BY
            CASE r.statut
                WHEN com.cabinet.backend.enums.StatutRdv.EN_CONSULTATION THEN 5
                WHEN com.cabinet.backend.enums.StatutRdv.EN_ATTENTE THEN 4
                WHEN com.cabinet.backend.enums.StatutRdv.CONFIRMEE THEN 3
                WHEN com.cabinet.backend.enums.StatutRdv.PLANIFIE THEN 2
                WHEN com.cabinet.backend.enums.StatutRdv.REALISEE THEN 1
                ELSE 0
            END DESC
    """)
    List<StatutRdv> findStatutsByPatient(
            @Param("patientId") UUID patientId
    );

    /* ==================================================
       7️⃣ RDV RÉALISÉS (FACTURATION)
       ================================================== */
    @Query("""
        SELECT r
        FROM RendezVous r
        WHERE r.statut = com.cabinet.backend.enums.StatutRdv.REALISEE
        ORDER BY r.dateRV DESC, r.heureRdv DESC
    """)
    List<RendezVous> findRendezVousRealises();

    /* ==================================================
       8️⃣ STATS PATIENT
       ================================================== */
    @Query("""
        SELECT COUNT(r)
        FROM RendezVous r
        WHERE r.patient.id = :patientId
          AND r.statut = com.cabinet.backend.enums.StatutRdv.REALISEE
          AND r.dateRV BETWEEN :start AND :end
    """)
    long countConsultationsBetween(
            @Param("patientId") UUID patientId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end
    );
    List<RendezVous> findByMedecinIdAndDateRVOrderByHeureRdvAsc(UUID medecinId, LocalDate dateRV);
    long countByMedecinIdAndDateRVBetween(UUID medecinId, LocalDate start, LocalDate end);
    long countByMedecinIdAndStatutAndDateRVBetween(UUID medecinId, StatutRdv statut, LocalDate start, LocalDate end);
    java.util.Optional<RendezVous> findFirstByPatientIdAndMedecinIdAndDateRV(UUID patientId, UUID medecinId, LocalDate dateRV);

    @org.springframework.data.jpa.repository.Query("SELECT r FROM RendezVous r WHERE r.medecin.id = :medecinId " +
            "AND (CAST(:start as date) IS NULL OR r.dateRV >= :start) " +
            "AND (CAST(:end as date) IS NULL OR r.dateRV <= :end) " +
            "AND (CAST(:statut as string) IS NULL OR r.statut = :statut) " +
            "ORDER BY r.dateRV DESC, r.heureRdv DESC")
    List<RendezVous> findHistorique(@org.springframework.data.repository.query.Param("medecinId") UUID medecinId,
                                    @org.springframework.data.repository.query.Param("start") LocalDate start,
                                    @org.springframework.data.repository.query.Param("end") LocalDate end,
                                    @org.springframework.data.repository.query.Param("statut") StatutRdv statut);
    long countByMedecinId(UUID medecinId);
    long countByMedecinIdAndDateRV(UUID medecinId, LocalDate date);
    long countByMedecinIdAndStatutInAndDateRVGreaterThanEqual(UUID medecinId, java.util.Collection<StatutRdv> statuts, LocalDate date);
    long countByMedecinIdAndStatut(UUID medecinId, StatutRdv statut);
}
