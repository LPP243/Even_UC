package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class EvenementResponse {

    @SerializedName("id")
    private Integer id;

    @SerializedName("titre")
    private String titre;

    @SerializedName("description")
    private String description;

    @SerializedName("lieu")
    private String lieu;

    @SerializedName("dateDebut")
    private String dateDebut;

    @SerializedName("dateFin")
    private String dateFin;

    @SerializedName("capacite")
    private Integer capacite;

    @SerializedName("placesRestantes")
    private long placesRestantes;

    @SerializedName("inscritsConfirmes")
    private long inscritsConfirmes;

    @SerializedName("statut")
    private String statut;

    @SerializedName("categorieId")
    private Integer categorieId;

    @SerializedName("categorie")
    private String categorie;

    @SerializedName("organisateurId")
    private Integer organisateurId;

    @SerializedName("organisateur")
    private String organisateur;

    public Integer getId() {
        return id;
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

    public long getPlacesRestantes() {
        return placesRestantes;
    }

    public long getInscritsConfirmes() {
        return inscritsConfirmes;
    }

    public String getStatut() {
        return statut;
    }

    public Integer getCategorieId() {
        return categorieId;
    }

    public String getCategorie() {
        return categorie;
    }

    public Integer getOrganisateurId() {
        return organisateurId;
    }

    public String getOrganisateur() {
        return organisateur;
    }
}
