package com.cabinet.backend.repository;



import com.cabinet.backend.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import com.cabinet.backend.entity.Cabinet;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {
    Integer countByCabinet(Cabinet cabinet);
}
