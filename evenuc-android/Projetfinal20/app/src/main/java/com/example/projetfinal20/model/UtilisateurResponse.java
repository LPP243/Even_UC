package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class UtilisateurResponse {

    @SerializedName("id")
    private Integer id;

    @SerializedName("nom")
    private String nom;

    @SerializedName("courriel")
    private String courriel;

    @SerializedName("role")
    private String role;

    @SerializedName("dateCreation")
    private String dateCreation;

    public Integer getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getRole() {
        return role;
    }

    public String getDateCreation() {
        return dateCreation;
    }
}
