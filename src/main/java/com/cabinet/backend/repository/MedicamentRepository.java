package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Medicament;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MedicamentRepository extends JpaRepository<Medicament, UUID> {
    @Query("SELECT m FROM Medicament m WHERE lower(m.nom) LIKE :query OR lower(m.description) LIKE :query")
    Page<Medicament> searchByNomOrDescription(@Param("query") String query, Pageable pageable);
    boolean existsByNomIgnoreCase(String nom);

    Optional<Medicament> findByNomIgnoreCase(String nom);
}
