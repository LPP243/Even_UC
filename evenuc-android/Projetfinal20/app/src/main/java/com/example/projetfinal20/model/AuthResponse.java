package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {

    @SerializedName("token")
    private String token;

    @SerializedName("type")
    private String type;

    @SerializedName("nom")
    private String nom;

    @SerializedName("role")
    private String role;

    public String getToken() {
        return token;
    }

    public String getType() {
        return type;
    }

    public String getNom() {
        return nom;
    }

    public String getRole() {
        return role;
    }
}
