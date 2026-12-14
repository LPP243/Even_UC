package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class ConnexionRequest {

    @SerializedName("courriel")
    private final String courriel;

    @SerializedName("motDePasse")
    private final String motDePasse;

    public ConnexionRequest(String courriel, String motDePasse) {
        this.courriel = courriel;
        this.motDePasse = motDePasse;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getMotDePasse() {
        return motDePasse;
    }
}
