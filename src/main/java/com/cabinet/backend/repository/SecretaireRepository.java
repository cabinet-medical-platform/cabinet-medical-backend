package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Secretaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SecretaireRepository extends JpaRepository<Secretaire, UUID> {
    Optional<Secretaire> findByEmail(String email);

    long countByActifTrue();
}