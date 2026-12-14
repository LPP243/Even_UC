package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class InscriptionResponse {

    @SerializedName("id")
    private Integer id;

    @SerializedName("evenementId")
    private Integer evenementId;

    @SerializedName("titre")
    private String titre;

    @SerializedName("lieu")
    private String lieu;

    @SerializedName("dateDebut")
    private String dateDebut;

    @SerializedName("dateFin")
    private String dateFin;

    @SerializedName("statutEvenement")
    private String statutEvenement;

    @SerializedName("etudiantId")
    private Integer etudiantId;

    @SerializedName("nomEtudiant")
    private String nomEtudiant;

    @SerializedName("courrielEtudiant")
    private String courrielEtudiant;

    @SerializedName("statut")
    private String statut;

    @SerializedName("dateDemande")
    private String dateDemande;

    public Integer getId() {
        return id;
    }

    public Integer getEvenementId() {
        return evenementId;
    }

    public String getTitre() {
        return titre;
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

    public String getStatutEvenement() {
        return statutEvenement;
    }

    public Integer getEtudiantId() {
        return etudiantId;
    }

    public String getNomEtudiant() {
        return nomEtudiant;
    }

    public String getCourrielEtudiant() {
        return courrielEtudiant;
    }

    public String getStatut() {
        return statut;
    }

    public String getDateDemande() {
        return dateDemande;
    }
}
