package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Cabinet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CabinetRepository extends JpaRepository<Cabinet, UUID> {

    long countByActifTrue();

    long countByActifFalse();

    List<Cabinet> findByMedecinIsNullAndActifTrue();
}
