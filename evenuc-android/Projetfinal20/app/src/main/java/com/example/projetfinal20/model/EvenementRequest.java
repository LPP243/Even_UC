package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class EvenementRequest {

    @SerializedName("titre")
    private final String titre;

    @SerializedName("description")
    private final String description;

    @SerializedName("lieu")
    private final String lieu;

    @SerializedName("dateDebut")
    private final String dateDebut;

    @SerializedName("dateFin")
    private final String dateFin;

    @SerializedName("capacite")
    private final Integer capacite;

    @SerializedName("categorieId")
    private final Integer categorieId;

    public EvenementRequest(
            String titre,
            String description,
            String lieu,
            String dateDebut,
            String dateFin,
            Integer capacite,
            Integer categorieId) {
        this.titre = titre;
        this.description = description;
        this.lieu = lieu;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.capacite = capacite;
        this.categorieId = categorieId;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getLieu() {
        return lieu;
    }

    public String getDateDebut() {
        return dateDebut;
    }

    public String getDateFin() {
        return dateFin;
    }

    public Integer getCapacite() {
        return capacite;
    }

    public Integer getCategorieId() {
        return categorieId;
    }
}
