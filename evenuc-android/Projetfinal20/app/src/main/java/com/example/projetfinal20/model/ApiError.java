package com.example.projetfinal20.model;

import com.google.gson.annotations.SerializedName;

public class ApiError {

    @SerializedName("statut")
    private int statut;

    @SerializedName("message")
    private String message;

    @SerializedName("horodatage")
    private String horodatage;

    public int getStatut() {
        return statut;
    }

    public String getMessage() {
        return message;
    }

    public String getHorodatage() {
        return horodatage;
    }
}
