package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Secretaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SecretaireRepository extends JpaRepository<Secretaire, UUID> {
    Page<Secretaire> findByCabinetId(UUID cabinetId, Pageable pageable);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, UUID id);
}
