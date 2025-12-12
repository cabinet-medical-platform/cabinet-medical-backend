package com.cabinet.backend.entity;

import com.cabinet.backend.enums.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue
    private UUID id;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private String message;

    private String patientNom;

    private boolean lue;

    private Date dateNotification;

    @ManyToOne
    @JoinColumn(name = "medecin_id")
    private Medecin medecin;


}
