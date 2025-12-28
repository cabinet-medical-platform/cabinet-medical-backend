package com.cabinet.backend.dto.Admin;

import lombok.Data;
import java.util.UUID;

@Data
public class AdminCabinetSimpleDto {
    private UUID id;
    private String nom;
}
