package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FactureRepository extends JpaRepository<Facture, UUID> {
}
