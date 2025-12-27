package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PatientLookupDTO {

    private String nom;
    private String prenom;
    private String tel;
}
