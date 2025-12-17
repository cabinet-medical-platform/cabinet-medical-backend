package com.cabinet.backend.service;

import com.cabinet.backend.dto.CreateCabinetDto;
import org.springframework.web.multipart.MultipartFile;

public interface CabinetService {

    void createCabinet(CreateCabinetDto dto, MultipartFile logo);
}
