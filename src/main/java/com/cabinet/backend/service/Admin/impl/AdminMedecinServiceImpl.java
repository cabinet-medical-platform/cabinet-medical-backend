package com.cabinet.backend.service.Admin.impl;

import com.cabinet.backend.dto.Admin.*;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.enums.RoleUtilisateur;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.service.Admin.AdminAbonnementService;
import com.cabinet.backend.service.Admin.AdminMedecinService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminMedecinServiceImpl implements AdminMedecinService {

    private final MedecinRepository medecinRepository;
    private final CabinetRepository cabinetRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminAbonnementService abonnementService;

    /* ================= GET ALL ================= */

    @Override
    public List<AdminMedecinDto> getAllMedecins() {

        abonnementService.verifierEtDesactiverCabinetsExpires();

        return medecinRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    /* ================= CREATE ================= */

    @Override
    public void createMedecin(AdminCreateMedecinDto dto) {

        Cabinet cabinet = cabinetRepository.findById(dto.getCabinetId())
                .orElseThrow(() -> new RuntimeException("Cabinet introuvable"));

        if (medecinRepository.existsByCabinet_Id(cabinet.getId())) {
            throw new RuntimeException("Ce cabinet possède déjà un médecin");
        }

        if (medecinRepository.existsByNumeroLicence(dto.getNumeroLicence())) {
            throw new RuntimeException("Numéro de licence déjà utilisé");
        }

        // 🔥 DÉMARRER L’ABONNEMENT LORS DE L’AFFECTATION
        if (cabinet.getDateDebutAbonnement() == null) {
            cabinet.setDateDebutAbonnement(LocalDate.now());
            cabinet.setActif(true);
        }

        Medecin medecin = Medecin.builder()
                .nom(dto.getNom())
                .prenom(dto.getPrenom())
                .email(dto.getEmail())
                .numTel(dto.getTelephone())
                .specialite(dto.getSpecialite())
                .numeroLicence(dto.getNumeroLicence())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(RoleUtilisateur.MEDECIN)
                .actif(true)
                .cabinet(cabinet)
                .build();

        medecinRepository.save(medecin);
    }

    /* ================= UPDATE ================= */

    @Override
    public void updateMedecin(UUID id, AdminUpdateMedecinDto dto) {
        Medecin medecin = medecinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Médecin introuvable"));

        if (dto.getNom() != null) medecin.setNom(dto.getNom());
        if (dto.getPrenom() != null) medecin.setPrenom(dto.getPrenom());
        if (dto.getEmail() != null) medecin.setEmail(dto.getEmail());
        if (dto.getTelephone() != null) medecin.setNumTel(dto.getTelephone());
        if (dto.getSpecialite() != null) medecin.setSpecialite(dto.getSpecialite());

        medecinRepository.save(medecin);
    }

    /* ================= DELETE ================= */

    @Override
    public void deleteMedecin(UUID id) {
        medecinRepository.deleteById(id);
    }

    /* ================= CABINETS DISPONIBLES ================= */

    @Override
    public List<AdminCabinetSimpleDto> getCabinetsDisponibles() {
        return cabinetRepository.findByMedecinIsNullAndActifTrue()
                .stream()
                .map(c -> {
                    AdminCabinetSimpleDto dto = new AdminCabinetSimpleDto();
                    dto.setId(c.getId());
                    dto.setNom(c.getNom());
                    return dto;
                })
                .toList();
    }


    /* ================= MAPPING ================= */

    private AdminMedecinDto mapToDto(Medecin m) {
        AdminMedecinDto dto = new AdminMedecinDto();
        dto.setId(m.getId());
        dto.setNom(m.getNom());
        dto.setPrenom(m.getPrenom());
        dto.setEmail(m.getEmail());
        dto.setTelephone(m.getNumTel());
        dto.setSpecialite(m.getSpecialite());
        dto.setNumeroLicence(m.getNumeroLicence());

        AdminMedecinDto.Cabinet c = new AdminMedecinDto.Cabinet();
        c.setId(m.getCabinet().getId());
        c.setNom(m.getCabinet().getNom());
        c.setActif(m.getCabinet().getActif());

        dto.setCabinet(c);
        return dto;
    }
}
