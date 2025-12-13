package com.cabinet.backend.dto;

import java.util.List;

public class DashboardSecretaireResponse {

    private long rdvAujourdHui;
    private long patientsEnAttente;
    private long appelsATraiter;
    private long tempsMoyen;
    private List<RendezVousTodayDTO> rdvToday;

    public DashboardSecretaireResponse(
            long rdvAujourdHui,
            long patientsEnAttente,
            long appelsATraiter,
            long tempsMoyen,
            List<RendezVousTodayDTO> rdvToday
    ) {
        this.rdvAujourdHui = rdvAujourdHui;
        this.patientsEnAttente = patientsEnAttente;
        this.appelsATraiter = appelsATraiter;
        this.tempsMoyen = tempsMoyen;
        this.rdvToday = rdvToday;
    }

    public long getRdvAujourdHui() {
        return rdvAujourdHui;
    }

    public long getPatientsEnAttente() {
        return patientsEnAttente;
    }

    public long getAppelsATraiter() {
        return appelsATraiter;
    }

    public long getTempsMoyen() {
        return tempsMoyen;
    }

    public List<RendezVousTodayDTO> getRdvToday() {
        return rdvToday;
    }
}
