package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Medecin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MedecinRepository extends JpaRepository<Medecin, UUID> {
    Optional<Medecin> findByEmail(String email);
    boolean existsByNumeroLicence(String numeroLicence);

    boolean existsByCabinet_Id(UUID cabinetId);
}
