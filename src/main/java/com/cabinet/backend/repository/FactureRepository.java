package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FactureRepository extends JpaRepository<Facture, UUID> {
    List<Facture> findByConsultationDossierMedicalPatientCin(String cin);
    boolean existsByConsultation_IdConsultation(UUID idConsultation);
}
