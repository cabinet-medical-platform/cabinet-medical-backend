package com.cabinet.backend.dto.Admin;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class CabinetSimpleDto {

    private UUID id;
    private String nom;
}
