package com.example.projetfinal20.ui.profil;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;

import com.example.projetfinal20.MainActivity;
import com.example.projetfinal20.R;
import com.example.projetfinal20.model.UtilisateurResponse;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfilFragment extends Fragment {

    private ProgressBar progressBar;
    private TextView tvNom;
    private TextView tvCourriel;
    private TextView tvRole;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        progressBar = view.findViewById(R.id.progress_profil);
        tvNom = view.findViewById(R.id.tv_profil_nom);
        tvCourriel = view.findViewById(R.id.tv_profil_courriel);
        tvRole = view.findViewById(R.id.tv_profil_role);
        MaterialButton btnDeconnexion = view.findViewById(R.id.btn_deconnexion);

        afficherInfosLocales();

        btnDeconnexion.setOnClickListener(v -> {
            sessionManager.clearSession();
            Toast.makeText(requireContext(), R.string.profil_deconnecte, Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).onSessionChanged();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        chargerProfil();
    }

    private void afficherInfosLocales() {
        String nom = sessionManager.getNom();
        String role = sessionManager.getRole();
        if (nom != null) {
            tvNom.setText(nom);
        }
        appliquerBadgeRole(role);
    }

    private void chargerProfil() {
        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getService(requireContext())
                .getMoi()
                .enqueue(new Callback<UtilisateurResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<UtilisateurResponse> call,
                            @NonNull Response<UtilisateurResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            UtilisateurResponse user = response.body();
                            tvNom.setText(user.getNom());
                            tvCourriel.setText(user.getCourriel());
                            appliquerBadgeRole(user.getRole());
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<UtilisateurResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void appliquerBadgeRole(String role) {
        if (SessionManager.ROLE_ORGANISATEUR.equals(role)) {
            tvRole.setText(R.string.auth_role_organisateur);
            int color = ContextCompat.getColor(requireContext(), R.color.evenuc_secondary);
            ViewCompat.setBackgroundTintList(tvRole, ColorStateList.valueOf(color));
        } else if (SessionManager.ROLE_ETUDIANT.equals(role)) {
            tvRole.setText(R.string.auth_role_etudiant);
            int color = ContextCompat.getColor(requireContext(), R.color.evenuc_primary);
            ViewCompat.setBackgroundTintList(tvRole, ColorStateList.valueOf(color));
        } else {
            tvRole.setText(role != null ? role : "");
        }
    }
}
