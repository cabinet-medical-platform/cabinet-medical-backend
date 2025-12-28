package com.cabinet.backend.service;

import com.cabinet.backend.dto.MedicamentDTO;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface MedicamentService {
    Page<MedicamentDTO> getAllMedicaments(int page, int size);
    Page<MedicamentDTO> searchMedicaments(String query, int page, int size);
    MedicamentDTO getMedicamentById(UUID id);
    MedicamentDTO addMedicament(MedicamentDTO dto);
    MedicamentDTO updateMedicament(UUID id, MedicamentDTO dto);
    void deleteMedicament(UUID id);
}
