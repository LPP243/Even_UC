package com.example.projetfinal20.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    public static final String ROLE_ETUDIANT = "ETUDIANT";
    public static final String ROLE_ORGANISATEUR = "ORGANISATEUR";

    private static final String PREFS_NAME = "evenuc_session";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_NOM = "user_nom";
    private static final String KEY_ROLE = "user_role";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String nom, String role) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_NOM, nom)
                .putString(KEY_ROLE, role)
                .apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getNom() {
        return prefs.getString(KEY_NOM, null);
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, null);
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.trim().isEmpty();
    }

    public boolean isEtudiant() {
        return isLoggedIn() && ROLE_ETUDIANT.equals(getRole());
    }

    public boolean isOrganisateur() {
        return isLoggedIn() && ROLE_ORGANISATEUR.equals(getRole());
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
