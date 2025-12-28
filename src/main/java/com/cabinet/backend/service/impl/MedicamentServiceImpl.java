package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.MedicamentDTO;
import com.cabinet.backend.entity.Medicament;
import com.cabinet.backend.repository.MedicamentRepository;
import com.cabinet.backend.service.MedicamentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicamentServiceImpl implements MedicamentService {

    private final MedicamentRepository repository;

    @Override
    public Page<MedicamentDTO> getAllMedicaments(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        return repository.findAll(pageable).map(this::toDto);
    }

    @Override
    public Page<MedicamentDTO> searchMedicaments(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        if (query == null || query.isBlank()) {
            return getAllMedicaments(page, size);
        }
        return repository.searchByNomOrDescription("%" + query.toLowerCase() + "%", pageable).map(this::toDto);
    }

    @Override
    public MedicamentDTO getMedicamentById(UUID id) {
        return repository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Médicament non trouvé avec l'ID : " + id));
    }

    @Override
    @Transactional
    public MedicamentDTO addMedicament(MedicamentDTO dto) {
        if (repository.existsByNomIgnoreCase(dto.getNom())) {
            throw new IllegalArgumentException("Un médicament avec ce nom existe déjà.");
        }
        Medicament entity = toEntity(dto);
        return toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public MedicamentDTO updateMedicament(UUID id, MedicamentDTO dto) {
        Medicament existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Médicament non trouvé avec l'ID : " + id));

        // Update fields
        existing.setNom(dto.getNom());
        existing.setDescription(dto.getDescription());
        
        return toDto(repository.save(existing));
    }

    @Override
    @Transactional
    public void deleteMedicament(UUID id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Médicament non trouvé avec l'ID : " + id);
        }
        // Note: You might want to check for constraints (e.g. if used in Ordonnances)
        // For now, we rely on database constraints or JPA
        repository.deleteById(id);
    }

    private MedicamentDTO toDto(Medicament entity) {
        return MedicamentDTO.builder()
                .id(entity.getId())
                .nom(entity.getNom())
                .description(entity.getDescription())
                .build();
    }

    private Medicament toEntity(MedicamentDTO dto) {
        return Medicament.builder()
                .nom(dto.getNom())
                .description(dto.getDescription())
                .build();
    }
}