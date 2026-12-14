package com.example.projetfinal20.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projetfinal20.MainActivity;
import com.example.projetfinal20.R;
import com.example.projetfinal20.model.AuthResponse;
import com.example.projetfinal20.model.ConnexionRequest;
import com.example.projetfinal20.model.InscriptionRequest;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthFragment extends Fragment {

    private boolean isInscriptionMode = false;

    private TextView tvTitre;
    private TextInputLayout tilNom;
    private TextInputLayout tilCourriel;
    private TextInputLayout tilMotDePasse;
    private TextInputEditText etNom;
    private TextInputEditText etCourriel;
    private TextInputEditText etMotDePasse;
    private LinearLayout layoutRole;
    private RadioGroup rgRole;
    private ProgressBar progressBar;
    private MaterialButton btnSoumettre;

    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_auth, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());

        tvTitre = view.findViewById(R.id.tv_auth_titre);
        MaterialButtonToggleGroup toggleGroup = view.findViewById(R.id.toggle_auth_mode);
        tilNom = view.findViewById(R.id.til_nom);
        tilCourriel = view.findViewById(R.id.til_courriel);
        tilMotDePasse = view.findViewById(R.id.til_mot_de_passe);
        etNom = view.findViewById(R.id.et_nom);
        etCourriel = view.findViewById(R.id.et_courriel);
        etMotDePasse = view.findViewById(R.id.et_mot_de_passe);
        layoutRole = view.findViewById(R.id.layout_role);
        rgRole = view.findViewById(R.id.rg_role);
        progressBar = view.findViewById(R.id.progress_auth);
        btnSoumettre = view.findViewById(R.id.btn_auth_soumettre);

        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                isInscriptionMode = (checkedId == R.id.btn_mode_inscription);
                mettreAJourModeUI();
            }
        });

        btnSoumettre.setOnClickListener(v -> soumettreFormulaire());
        mettreAJourModeUI();
    }

    private void mettreAJourModeUI() {
        effacerErreurs();
        if (isInscriptionMode) {
            tvTitre.setText(R.string.auth_titre_inscription);
            tilNom.setVisibility(View.VISIBLE);
            layoutRole.setVisibility(View.VISIBLE);
            btnSoumettre.setText(R.string.auth_btn_sinscrire);
        } else {
            tvTitre.setText(R.string.auth_titre_connexion);
            tilNom.setVisibility(View.GONE);
            layoutRole.setVisibility(View.GONE);
            btnSoumettre.setText(R.string.auth_btn_se_connecter);
        }
    }

    private void effacerErreurs() {
        tilNom.setError(null);
        tilCourriel.setError(null);
        tilMotDePasse.setError(null);
    }

    private void soumettreFormulaire() {
        effacerErreurs();

        String nom = getText(etNom);
        String courriel = getText(etCourriel);
        String motDePasse = getTextRaw(etMotDePasse);

        boolean valide = true;

        if (isInscriptionMode && nom.isEmpty()) {
            tilNom.setError(getString(R.string.auth_err_nom_requis));
            valide = false;
        }

        if (courriel.isEmpty()) {
            tilCourriel.setError(getString(R.string.auth_err_courriel_requis));
            valide = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(courriel).matches()) {
            tilCourriel.setError(getString(R.string.auth_err_courriel_invalide));
            valide = false;
        }

        if (motDePasse.isEmpty()) {
            tilMotDePasse.setError(getString(R.string.auth_err_mdp_requis));
            valide = false;
        } else if (isInscriptionMode && motDePasse.length() < 8) {
            tilMotDePasse.setError(getString(R.string.auth_err_mdp_court));
            valide = false;
        }

        String role = null;
        if (isInscriptionMode) {
            int checkedRoleId = rgRole.getCheckedRadioButtonId();
            if (checkedRoleId == R.id.rb_etudiant) {
                role = SessionManager.ROLE_ETUDIANT;
            } else if (checkedRoleId == R.id.rb_organisateur) {
                role = SessionManager.ROLE_ORGANISATEUR;
            } else {
                Toast.makeText(requireContext(), R.string.auth_err_role_requis, Toast.LENGTH_SHORT).show();
                valide = false;
            }
        }

        if (!valide) {
            return;
        }

        if (isInscriptionMode) {
            appelerInscription(new InscriptionRequest(nom, courriel, motDePasse, role));
        } else {
            appelerConnexion(new ConnexionRequest(courriel, motDePasse));
        }
    }

    private void appelerConnexion(ConnexionRequest request) {
        setChargement(true);
        ApiClient.getService(requireContext())
                .connexion(request)
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<AuthResponse> call,
                            @NonNull Response<AuthResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful() && response.body() != null) {
                            traiterSuccesAuth(response.body(), false);
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, false);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void appelerInscription(InscriptionRequest request) {
        setChargement(true);
        ApiClient.getService(requireContext())
                .inscription(request)
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<AuthResponse> call,
                            @NonNull Response<AuthResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful() && response.body() != null) {
                            traiterSuccesAuth(response.body(), true);
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, false);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void traiterSuccesAuth(AuthResponse authResponse, boolean depuisInscription) {
        sessionManager.saveSession(
                authResponse.getToken(),
                authResponse.getNom(),
                authResponse.getRole());

        int msgRes = depuisInscription
                ? R.string.auth_succes_inscription
                : R.string.auth_succes_connexion;
        Toast.makeText(
                requireContext(),
                getString(msgRes, authResponse.getNom()),
                Toast.LENGTH_SHORT).show();

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onSessionChanged();
        }
    }

    private void setChargement(boolean chargement) {
        progressBar.setVisibility(chargement ? View.VISIBLE : View.GONE);
        btnSoumettre.setEnabled(!chargement);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private String getTextRaw(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString() : "";
    }
}
