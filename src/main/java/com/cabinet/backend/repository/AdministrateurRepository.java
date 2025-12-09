package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AdministrateurRepository extends JpaRepository<Administrateur, UUID> {
}
