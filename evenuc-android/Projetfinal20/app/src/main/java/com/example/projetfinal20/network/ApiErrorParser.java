package com.example.projetfinal20.network;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.projetfinal20.MainActivity;
import com.example.projetfinal20.R;
import com.example.projetfinal20.model.ApiError;
import com.example.projetfinal20.utils.SessionManager;
import com.google.gson.Gson;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Response;

public final class ApiErrorParser {

    public static final String EXTRA_REDIRECT_CONNEXION = "extra_redirect_connexion";

    private static final Gson GSON = new Gson();

    private ApiErrorParser() {
    }

    public static String parseMessage(Context context, Response<?> response) {
        if (response != null) {
            try (ResponseBody errorBody = response.errorBody()) {
                if (errorBody != null) {
                    String rawJson = errorBody.string();
                    if (!rawJson.trim().isEmpty()) {
                        ApiError apiError = GSON.fromJson(rawJson, ApiError.class);
                        if (apiError != null
                                && apiError.getMessage() != null
                                && !apiError.getMessage().trim().isEmpty()) {
                            return apiError.getMessage();
                        }
                    }
                }
            } catch (IOException | RuntimeException ignored) {
                // Fallback vers le message générique
            }
        }
        return context.getString(R.string.erreur_inconnue);
    }

    /**
     * Gère une réponse HTTP non réussie :
     * - Si code == 401 et handle401AsSessionExpired == true : vide la session et redirige vers Connexion.
     * - Sinon : affiche le message d'erreur du serveur dans un Toast.
     *
     * @return true si une redirection pour session expirée (401) a été déclenchée.
     */
    public static boolean handleErrorResponse(
            Context context,
            Response<?> response,
            boolean handle401AsSessionExpired) {
        if (context == null) {
            return false;
        }
        if (response != null && response.code() == 401 && handle401AsSessionExpired) {
            handleSessionExpired(context);
            return true;
        }
        String message = parseMessage(context, response);
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        return false;
    }

    public static void handleSessionExpired(Context context) {
        if (context == null) {
            return;
        }
        new SessionManager(context).clearSession();
        Toast.makeText(context, R.string.erreur_session_expiree, Toast.LENGTH_LONG).show();

        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_REDIRECT_CONNEXION, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    public static void handleNetworkFailure(Context context) {
        if (context == null) {
            return;
        }
        Toast.makeText(context, R.string.erreur_reseau, Toast.LENGTH_LONG).show();
    }
}
