package com.cabinet.backend.service.Admin.impl;

import com.cabinet.backend.dto.Admin.AdminCabinetDto;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.enums.EtatAbonnement;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.service.Admin.AdminCabinetService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminCabinetServiceImpl implements AdminCabinetService {

    private final CabinetRepository cabinetRepository;

    private static final int DUREE_ABONNEMENT_JOURS = 365;

    /* ================= GET ALL ================= */

    @Override
    public List<AdminCabinetDto> getAll() {
        return cabinetRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    /* ================= CREATE ================= */

    @Override
    public AdminCabinetDto create(
            String nom,
            String specialite,
            String siege,
            MultipartFile logo
    ) {
        Cabinet cabinet = Cabinet.builder()
                .nom(nom)
                .specialite(specialite)
                .siege(siege)
                .logo(logo != null ? logo.getOriginalFilename() : null)
                .actif(true)
                .dateDebutAbonnement(LocalDate.now())
                .build();

        cabinetRepository.save(cabinet);
        return toDto(cabinet);
    }

    /* ================= UPDATE (OBLIGATOIRE) ================= */

    @Override
    public AdminCabinetDto update(
            UUID id,
            String nom,
            String specialite,
            String siege,
            MultipartFile logo
    ) {
        Cabinet cabinet = cabinetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cabinet introuvable"));

        if (nom != null) cabinet.setNom(nom);
        if (specialite != null) cabinet.setSpecialite(specialite);
        if (siege != null) cabinet.setSiege(siege);
        if (logo != null) cabinet.setLogo(logo.getOriginalFilename());

        cabinetRepository.save(cabinet);
        return toDto(cabinet);
    }

    /* ================= RENEW ================= */

    @Override
    public AdminCabinetDto renew(UUID id) {
        Cabinet cabinet = cabinetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cabinet introuvable"));

        cabinet.setDateDebutAbonnement(LocalDate.now());
        cabinet.setActif(true);

        cabinet = cabinetRepository.saveAndFlush(cabinet); // 🔑 IMPORTANT

        return toDto(cabinet);
    }

    /* ================= DELETE ================= */

    @Override
    public void delete(UUID id) {
        cabinetRepository.deleteById(id);
    }

    /* ================= LOGIQUE MÉTIER ================= */

    private AdminCabinetDto toDto(Cabinet c) {

        AdminCabinetDto dto = new AdminCabinetDto();

        dto.setId(c.getId());
        dto.setNom(c.getNom());
        dto.setSpecialite(c.getSpecialite());
        dto.setSiege(c.getSiege());
        dto.setLogo(c.getLogo());
        dto.setActif(c.getActif());
        dto.setDateCreation(c.getDateCreation());
        dto.setDateDebutAbonnement(c.getDateDebutAbonnement());

        if (c.getDateDebutAbonnement() == null) {
            dto.setJoursRestants(0);
            dto.setEtatAbonnement(EtatAbonnement.EXPIRE);
            return dto;
        }

        long joursEcoules = ChronoUnit.DAYS.between(
                c.getDateDebutAbonnement(),
                LocalDate.now()
        );

        int joursRestants = (int) (DUREE_ABONNEMENT_JOURS - joursEcoules);
        dto.setJoursRestants(joursRestants);

        if (joursRestants <= 0) {
            dto.setEtatAbonnement(EtatAbonnement.EXPIRE);
        } else if (joursRestants <= 3) {
            dto.setEtatAbonnement(EtatAbonnement.ALERTE_3J);
        } else if (joursRestants <= 7) {
            dto.setEtatAbonnement(EtatAbonnement.ALERTE_7J);
        } else {
            dto.setEtatAbonnement(EtatAbonnement.ACTIF);
        }

        return dto;
    }
}
