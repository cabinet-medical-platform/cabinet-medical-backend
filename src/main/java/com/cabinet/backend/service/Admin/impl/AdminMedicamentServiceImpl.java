package com.cabinet.backend.service.Admin.impl;

import com.cabinet.backend.dto.Admin.AdminCreateMedicamentDto;
import com.cabinet.backend.dto.Admin.AdminMedicamentDto;
import com.cabinet.backend.dto.Admin.AdminUpdateMedicamentDto;
import com.cabinet.backend.entity.Medicament;
import com.cabinet.backend.repository.MedicamentRepository;
import com.cabinet.backend.service.Admin.AdminMedicamentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminMedicamentServiceImpl implements AdminMedicamentService {

    private final MedicamentRepository medicamentRepository;

    /* =========================
       📄 GET ALL
       ========================= */
    @Override
    public List<AdminMedicamentDto> getAll() {
        return medicamentRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    /* =========================
       ➕ CREATE
       ========================= */
    @Override
    public AdminMedicamentDto create(AdminCreateMedicamentDto dto) {

        if (dto.getNom() == null || dto.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom du médicament est obligatoire");
        }

        String normalizedNom = dto.getNom().trim();

        // 🔒 RÈGLE MÉTIER : médicament déjà existant
        if (medicamentRepository.existsByNomIgnoreCase(normalizedNom)) {
            throw new RuntimeException(
                    "Un médicament avec ce nom existe déjà"
            );
        }

        Medicament medicament = new Medicament();
        medicament.setNom(normalizedNom);

        return toDto(medicamentRepository.save(medicament));
    }

    /* =========================
       ✏️ UPDATE
       ========================= */
    @Override
    public AdminMedicamentDto update(UUID id, AdminUpdateMedicamentDto dto) {

        Medicament medicament = medicamentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Médicament introuvable"));

        if (dto.getNom() != null && !dto.getNom().trim().isEmpty()) {

            String normalizedNom = dto.getNom().trim();

            // 🔒 Changement réel de nom ?
            if (!normalizedNom.equalsIgnoreCase(medicament.getNom())) {

                // 🔒 Vérifier si un autre médicament a déjà ce nom
                medicamentRepository.findByNomIgnoreCase(normalizedNom)
                        .ifPresent(existing -> {
                            if (!existing.getId().equals(medicament.getId())) {
                                throw new RuntimeException(
                                        "Un autre médicament avec ce nom existe déjà"
                                );
                            }
                        });

                medicament.setNom(normalizedNom);
            }
        }

        return toDto(medicamentRepository.save(medicament));
    }

    /* =========================
       🗑 DELETE
       ========================= */
    @Override
    public void delete(UUID id) {
        medicamentRepository.deleteById(id);
    }

    /* =========================
       🔁 MAPPER DTO
       ========================= */
    private AdminMedicamentDto toDto(Medicament m) {
        AdminMedicamentDto dto = new AdminMedicamentDto();
        dto.setId(m.getId());
        dto.setNom(m.getNom());
        return dto;
    }
}
