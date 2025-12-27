package com.cabinet.backend.dto.Admin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MedecinSpecialiteDto {
    private String specialite;
    private Long total;
}
