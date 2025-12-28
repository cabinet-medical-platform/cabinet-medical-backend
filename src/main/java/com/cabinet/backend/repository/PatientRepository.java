package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.cabinet.backend.entity.Cabinet;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    /* ===============================
       BASIC
       =============================== */

    Optional<Patient> findByCin(String cin);

    /* ===============================
       FILTER BY CABINET (CORRECT)
       =============================== */

    // Liste simple
    List<Patient> findByCabinet_Id(UUID cabinetId);

    // Pagination
    Page<Patient> findByCabinet_Id(UUID cabinetId, Pageable pageable);

    // Count
    long countByCabinet_Id(UUID cabinetId);

    /* ===============================
       SEARCH (Nom / Prénom / CIN)
       =============================== */

    @Query("""
    SELECT p
    FROM Patient p
    WHERE p.cabinet.id = :cabinetId
      AND (
           LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%'))
        OR LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%'))
        OR LOWER(p.cin) LIKE LOWER(CONCAT('%', :q, '%'))
      )
    ORDER BY
      CASE
        WHEN LOWER(p.nom) LIKE LOWER(CONCAT(:q, '%')) THEN 1
        WHEN LOWER(p.prenom) LIKE LOWER(CONCAT(:q, '%')) THEN 1
        WHEN LOWER(p.cin) LIKE LOWER(CONCAT(:q, '%')) THEN 1
        WHEN LOWER(p.nom) LIKE LOWER(CONCAT('%', :q, '%')) THEN 2
        WHEN LOWER(p.prenom) LIKE LOWER(CONCAT('%', :q, '%')) THEN 2
        WHEN LOWER(p.cin) LIKE LOWER(CONCAT('%', :q, '%')) THEN 2
        ELSE 3
      END,
      p.nom ASC
""")
    Page<Patient> searchOrdered(
            @Param("cabinetId") UUID cabinetId,
            @Param("q") String q,
            Pageable pageable
    );


    /* ===============================
       DASHBOARD / STATS
       =============================== */




    Integer countByCabinet(Cabinet cabinet);


    @Query("""
        SELECT COUNT(p)
        FROM Patient p
        WHERE p.cabinet.id = :cabinetId
          AND p.createdAt BETWEEN :start AND :end
    """)
    long countPatientsCreatedBetween(
            @Param("cabinetId") UUID cabinetId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
    List<Patient> findByCabinetId(UUID cabinetId);

    @Query("SELECT p FROM Patient p WHERE p.cabinet.id = :cabinetId " +
            "AND (LOWER(p.nom) LIKE CAST(:query as string) " +
            "OR LOWER(p.prenom) LIKE CAST(:query as string) " +
            "OR LOWER(p.cin) LIKE CAST(:query as string))")
    List<Patient> searchPatients(@Param("cabinetId") UUID cabinetId, @Param("query") String query);

    @Query("SELECT DISTINCT p FROM Patient p JOIN p.dossierMedical dm JOIN dm.historiqueConsultations c WHERE c.medecin.id = :medecinId")
    List<Patient> findPatientsByMedecinId(@Param("medecinId") UUID medecinId);

    long countByCabinetId(UUID cabinetId);

    long countByCabinetIdAndDossierMedical_DateCreationBetween(UUID cabinetId, LocalDate start, LocalDate end);

    long countByCabinetIdAndSexe(UUID cabinetId, String sexe);
}
