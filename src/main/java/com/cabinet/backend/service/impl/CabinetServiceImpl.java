package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreateCabinetDto;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.service.CabinetService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CabinetServiceImpl implements CabinetService {

    private final CabinetRepository cabinetRepository;

    public CabinetServiceImpl(CabinetRepository cabinetRepository) {
        this.cabinetRepository = cabinetRepository;
    }

    @Override
    public void createCabinet(CreateCabinetDto dto, MultipartFile logo) {

        String logoName = null;

        if (logo != null && !logo.isEmpty()) {
            logoName = logo.getOriginalFilename(); // temporaire
        }

        Cabinet cabinet = Cabinet.builder()
                .nom(dto.getNom())
                .siege(dto.getSiege())
                .specialite(dto.getSpecialite())
                .logo(logoName)
                .actif(true)
                .build();

        cabinetRepository.save(cabinet);
    }
}
