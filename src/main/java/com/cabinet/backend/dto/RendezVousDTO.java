package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVousDTO {
    private UUID id;
    private String heure;
    private String nomPatient;
    private String cin;
    private String type;
    private String statut;
    private boolean urgent;

}
