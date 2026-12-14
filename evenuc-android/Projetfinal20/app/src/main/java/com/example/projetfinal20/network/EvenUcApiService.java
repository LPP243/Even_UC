package com.example.projetfinal20.network;

import com.example.projetfinal20.model.AuthResponse;
import com.example.projetfinal20.model.CategorieResponse;
import com.example.projetfinal20.model.ConnexionRequest;
import com.example.projetfinal20.model.EvenementRequest;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.model.InscriptionRequest;
import com.example.projetfinal20.model.InscriptionResponse;
import com.example.projetfinal20.model.StatutInscriptionRequest;
import com.example.projetfinal20.model.UtilisateurResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface EvenUcApiService {

    // Authentification & Profil
    @POST("api/auth/connexion")
    Call<AuthResponse> connexion(@Body ConnexionRequest request);

    @POST("api/auth/inscription")
    Call<AuthResponse> inscription(@Body InscriptionRequest request);

    @GET("api/moi")
    Call<UtilisateurResponse> getMoi();

    // Catégories & Événements publics
    @GET("api/categories")
    Call<List<CategorieResponse>> getCategories();

    @GET("api/evenements")
    Call<List<EvenementResponse>> getEvenements(
            @Query("categorie") Integer categorieId,
            @Query("recherche") String recherche);

    @GET("api/evenements/{id}")
    Call<EvenementResponse> getEvenement(@Path("id") int evenementId);

    // Événements (Organisateur)
    @GET("api/organisateur/evenements")
    Call<List<EvenementResponse>> getMesEvenementsOrganisateur();

    @POST("api/evenements")
    Call<EvenementResponse> creerEvenement(@Body EvenementRequest request);

    @PUT("api/evenements/{id}")
    Call<EvenementResponse> modifierEvenement(
            @Path("id") int evenementId,
            @Body EvenementRequest request);

    @PATCH("api/evenements/{id}/annuler")
    Call<EvenementResponse> annulerEvenement(@Path("id") int evenementId);

    @DELETE("api/evenements/{id}")
    Call<Void> supprimerEvenement(@Path("id") int evenementId);

    // Inscriptions (Étudiant & Organisateur)
    @POST("api/evenements/{id}/inscriptions")
    Call<InscriptionResponse> inscrireEvenement(@Path("id") int evenementId);

    @GET("api/moi/inscriptions")
    Call<List<InscriptionResponse>> getMesInscriptions();

    @GET("api/evenements/{id}/inscriptions")
    Call<List<InscriptionResponse>> getInscritsEvenement(@Path("id") int evenementId);

    @PATCH("api/inscriptions/{id}/statut")
    Call<InscriptionResponse> changerStatutInscription(
            @Path("id") int inscriptionId,
            @Body StatutInscriptionRequest request);
}
