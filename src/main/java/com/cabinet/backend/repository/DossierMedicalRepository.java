package com.cabinet.backend.repository;

import com.cabinet.backend.entity.DossierMedical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DossierMedicalRepository extends JpaRepository<DossierMedical, UUID> {
    long countByPatientCabinetIdAndDateCreationBetween(UUID cabinetId, LocalDate start, LocalDate end);

    long countByPatientCabinetId(UUID cabinetId);

    Page<DossierMedical> findByPatientCabinetId(UUID cabinetId, Pageable pageable);

    Optional<DossierMedical> findByIdDossierAndPatientCabinetId(UUID dossierId, UUID cabinetId);

    @Query("SELECT d FROM DossierMedical d WHERE d.patient.cabinet.id = :cabinetId " +
           "AND (LOWER(d.patient.nom) LIKE CAST(:query as string) " +
           "OR LOWER(d.patient.prenom) LIKE CAST(:query as string) " +
           "OR LOWER(d.patient.cin) LIKE CAST(:query as string))")
    List<DossierMedical> searchByCabinetIdAndPatient(@Param("cabinetId") UUID cabinetId, @Param("query") String query);

    @Query(value = "SELECT d FROM DossierMedical d LEFT JOIN d.historiqueConsultations c " +
                  "WHERE d.patient.cabinet.id = :cabinetId GROUP BY d.idDossier " +
                  "ORDER BY COALESCE(MAX(c.dateConsultation), d.dateCreation) DESC",
           countQuery = "SELECT COUNT(d) FROM DossierMedical d WHERE d.patient.cabinet.id = :cabinetId")
    Page<DossierMedical> findAllOrderByDernierVisite(@Param("cabinetId") UUID cabinetId, Pageable pageable);
}