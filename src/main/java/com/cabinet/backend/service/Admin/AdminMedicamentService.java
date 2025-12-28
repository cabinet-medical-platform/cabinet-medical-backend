package com.cabinet.backend.service.Admin;

import com.cabinet.backend.dto.Admin.AdminCreateMedicamentDto;
import com.cabinet.backend.dto.Admin.AdminMedicamentDto;
import com.cabinet.backend.dto.Admin.AdminUpdateMedicamentDto;

import java.util.List;
import java.util.UUID;

public interface AdminMedicamentService {

    List<AdminMedicamentDto> getAll();

    AdminMedicamentDto create(AdminCreateMedicamentDto dto);

    AdminMedicamentDto update(UUID id, AdminUpdateMedicamentDto dto);

    void delete(UUID id);
}
