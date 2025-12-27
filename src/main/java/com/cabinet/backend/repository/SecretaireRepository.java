package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Secretaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SecretaireRepository extends JpaRepository<Secretaire, UUID> {
    Optional<Secretaire> findByEmail(String email);
}
