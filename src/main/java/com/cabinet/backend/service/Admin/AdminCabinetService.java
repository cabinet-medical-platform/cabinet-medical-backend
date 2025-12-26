package com.cabinet.backend.service.Admin;

import com.cabinet.backend.dto.Admin.AdminCabinetDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface AdminCabinetService {

    List<AdminCabinetDto> getAll();

    AdminCabinetDto create(
            String nom,
            String specialite,
            String siege,
            MultipartFile logo
    );

    AdminCabinetDto update(
            UUID id,
            String nom,
            String specialite,
            String siege,
            MultipartFile logo
    );

    AdminCabinetDto renew(UUID id);

    void delete(UUID id);
}
