package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class InscriptionRequest {

    @SerializedName("nom")
    private final String nom;

    @SerializedName("courriel")
    private final String courriel;

    @SerializedName("motDePasse")
    private final String motDePasse;

    @SerializedName("role")
    private final String role;

    public InscriptionRequest(String nom, String courriel, String motDePasse, String role) {
        this.nom = nom;
        this.courriel = courriel;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public String getNom() {
        return nom;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public String getRole() {
        return role;
    }
}
