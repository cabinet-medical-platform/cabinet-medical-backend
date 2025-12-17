package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Cabinet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CabinetRepository extends JpaRepository<Cabinet, UUID> {

    long countByActifTrue();

    List<Cabinet> findTop5ByOrderByDateCreationDesc();
}