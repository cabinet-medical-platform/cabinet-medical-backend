package com.cabinet.backend.dto;



import lombok.Data;


import java.util.Date;
import java.util.UUID;

@Data
public class PatientDto {
    private UUID id;
    private String nom;
    private String prenom;
    private String cin;
    private Date dateNaissance;
    private String tel;
}
