package com.cabinet.backend.repository;

import com.cabinet.backend.entity.DossierMedical;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface DossierMedicalRepository extends JpaRepository<DossierMedical, UUID> {
    long countByPatientCabinetIdAndDateCreationBetween(UUID cabinetId, LocalDate start, LocalDate end);
}
