package com.cabinet.backend.service;

import com.cabinet.backend.dto.CreateSecretaireDTO;
import com.cabinet.backend.dto.SecretaireDTO;
import com.cabinet.backend.dto.UpdateSecretaireDTO;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface SecretaireService {
    Page<SecretaireDTO> getAllSecretaires(int page, int size);
    SecretaireDTO getSecretaireById(UUID id);
    SecretaireDTO createSecretaire(CreateSecretaireDTO dto);
    SecretaireDTO updateSecretaire(UUID id, UpdateSecretaireDTO dto);
    void deleteSecretaire(UUID id);
}
