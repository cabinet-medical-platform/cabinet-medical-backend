package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MedicamentRepository extends JpaRepository<Medicament, UUID> {
}
