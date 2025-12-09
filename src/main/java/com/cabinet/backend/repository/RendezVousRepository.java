package com.cabinet.backend.repository;

import com.cabinet.backend.entity.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RendezVousRepository extends JpaRepository<RendezVous, UUID> {
}
