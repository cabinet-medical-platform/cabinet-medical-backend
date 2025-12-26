package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreateSecretaireDTO;
import com.cabinet.backend.dto.SecretaireDTO;
import com.cabinet.backend.dto.UpdateSecretaireDTO;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.entity.Secretaire;
import com.cabinet.backend.enums.RoleUtilisateur;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.SecretaireRepository;
import com.cabinet.backend.service.SecretaireService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SecretaireServiceImpl implements SecretaireService {

    private final SecretaireRepository secretaireRepository;
    private final MedecinRepository medecinRepository;
    private final PasswordEncoder passwordEncoder;

    // Helper pour récupérer le cabinet du médecin connecté
    private Cabinet getCurrentCabinet() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Medecin medecin = medecinRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Médecin non trouvé"));
        
        if (medecin.getCabinet() == null) {
            throw new IllegalStateException("Le médecin n'est associé à aucun cabinet");
        }
        return medecin.getCabinet();
    }

    @Override
    public Page<SecretaireDTO> getAllSecretaires(int page, int size) {
        Cabinet cabinet = getCurrentCabinet();
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        return secretaireRepository.findByCabinetId(cabinet.getId(), pageable)
                .map(this::toDto);
    }

    @Override
    public SecretaireDTO getSecretaireById(UUID id) {
        Cabinet cabinet = getCurrentCabinet();
        return secretaireRepository.findById(id)
                .filter(s -> s.getCabinet().getId().equals(cabinet.getId()))
                .map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Secrétaire non trouvée"));
    }

    @Override
    @Transactional
    public SecretaireDTO createSecretaire(CreateSecretaireDTO dto) {
        Cabinet cabinet = getCurrentCabinet();
        
        if (secretaireRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Un utilisateur avec cet email existe déjà");
        }

        Secretaire secretaire = new Secretaire();
        secretaire.setNom(dto.getNom());
        secretaire.setPrenom(dto.getPrenom());
        secretaire.setEmail(dto.getEmail());
        secretaire.setPassword(passwordEncoder.encode(dto.getPassword()));
        secretaire.setNumTel(dto.getNumTel());
        secretaire.setRole(RoleUtilisateur.SECRETAIRE);
        secretaire.setCabinet(cabinet);
        secretaire.setActif(true);

        return toDto(secretaireRepository.save(secretaire));
    }

    @Override
    @Transactional
    public SecretaireDTO updateSecretaire(UUID id, UpdateSecretaireDTO dto) {
        Cabinet cabinet = getCurrentCabinet();
        
        Secretaire secretaire = secretaireRepository.findById(id)
                .filter(s -> s.getCabinet().getId().equals(cabinet.getId()))
                .orElseThrow(() -> new EntityNotFoundException("Secrétaire non trouvée"));

        if (secretaireRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new IllegalArgumentException("Un autre utilisateur utilise déjà cet email");
        }

        secretaire.setNom(dto.getNom());
        secretaire.setPrenom(dto.getPrenom());
        secretaire.setEmail(dto.getEmail());
        secretaire.setNumTel(dto.getNumTel());

        if (dto.getNewPassword() != null && !dto.getNewPassword().isBlank()) {
            secretaire.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        }

        return toDto(secretaireRepository.save(secretaire));
    }

    @Override
    @Transactional
    public void deleteSecretaire(UUID id) {
        Cabinet cabinet = getCurrentCabinet();
        Secretaire secretaire = secretaireRepository.findById(id)
                .filter(s -> s.getCabinet().getId().equals(cabinet.getId()))
                .orElseThrow(() -> new EntityNotFoundException("Secrétaire non trouvée"));
        
        secretaireRepository.delete(secretaire);
    }

    private SecretaireDTO toDto(Secretaire entity) {
        return SecretaireDTO.builder()
                .id(entity.getId())
                .nom(entity.getNom())
                .prenom(entity.getPrenom())
                .email(entity.getEmail())
                .numTel(entity.getNumTel())
                .build();
    }
}
