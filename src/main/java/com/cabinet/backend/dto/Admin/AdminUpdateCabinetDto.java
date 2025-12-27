package com.cabinet.backend.dto.Admin;

import lombok.Data;

@Data
public class AdminUpdateCabinetDto {

    private String nom;
    private String specialite;
    private String siege;
    private Boolean actif;
    private String logo;
}
