package com.cabinet.backend.repository;

import com.cabinet.backend.entity.DocumentMedical;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentMedicalRepository extends JpaRepository<DocumentMedical, UUID> {
}
