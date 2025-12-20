package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Cabinet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CabinetRepository extends JpaRepository<Cabinet, UUID> {

    Optional<Cabinet> findByActifTrue();

}
