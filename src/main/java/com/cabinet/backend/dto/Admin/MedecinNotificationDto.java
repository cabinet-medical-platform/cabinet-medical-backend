package com.cabinet.backend.dto.Admin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MedecinNotificationDto {

    private String nom;
    private String prenom;
    private String nomCabinet;
}
