package com.cabinet.backend.repository;



import com.cabinet.backend.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    List<Patient> findByCabinetId(UUID cabinetId);

    @Query("SELECT p FROM Patient p WHERE p.cabinet.id = :cabinetId " +
           "AND (LOWER(p.nom) LIKE CAST(:query as string) " +
           "OR LOWER(p.prenom) LIKE CAST(:query as string) " +
           "OR LOWER(p.cin) LIKE CAST(:query as string))")
    List<Patient> searchPatients(@Param("cabinetId") UUID cabinetId, @Param("query") String query);

    long countByCabinetId(UUID cabinetId);

    long countByCabinetIdAndDossierMedical_DateCreationBetween(UUID cabinetId, LocalDate start, LocalDate end);

    long countByCabinetIdAndSexe(UUID cabinetId, String sexe);
}