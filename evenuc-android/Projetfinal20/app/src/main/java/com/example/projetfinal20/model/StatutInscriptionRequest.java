package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class StatutInscriptionRequest {

    @SerializedName("statut")
    private final String statut;

    public StatutInscriptionRequest(String statut) {
        this.statut = statut;
    }

    public String getStatut() {
        return statut;
    }
}
