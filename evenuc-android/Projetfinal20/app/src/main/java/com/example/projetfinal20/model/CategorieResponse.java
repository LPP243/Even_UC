package com.example.projetfinal20.model;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class CategorieResponse {

    @SerializedName("id")
    private Integer id;

    @SerializedName("nom")
    private String nom;

    public CategorieResponse() {
    }

    public CategorieResponse(Integer id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public Integer getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    @NonNull
    @Override
    public String toString() {
        return nom != null ? nom : "";
    }
}
