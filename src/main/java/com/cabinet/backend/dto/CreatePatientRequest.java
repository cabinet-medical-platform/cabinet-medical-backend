package com.cabinet.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Date;

@Data
public class CreatePatientRequest {

    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    @NotBlank
    private String cin;

    private Date dateNaissance;

    private String sexe;

    private String typeMutuelle;

    private String tel;
}
