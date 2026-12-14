package com.example.projetfinal20.ui.evenements;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.model.InscriptionResponse;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.utils.DateUtils;
import com.example.projetfinal20.utils.SessionManager;
import com.example.projetfinal20.utils.StatusBadgeHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EvenementDetailActivity extends AppCompatActivity {

    public static final String EXTRA_EVENEMENT_ID = "extra_evenement_id";

    private int evenementId = -1;
    private SessionManager sessionManager;

    private View layoutContenu;
    private ProgressBar progressBar;
    private TextView tvCategorie;
    private TextView tvStatut;
    private TextView tvPlacesBadge;
    private TextView tvTitre;
    private TextView tvDateDebut;
    private TextView tvDateFin;
    private TextView tvLieu;
    private TextView tvCapacite;
    private TextView tvOrganisateur;
    private TextView tvDescription;
    private MaterialButton btnInscrire;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_evenement_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        evenementId = getIntent().getIntExtra(EXTRA_EVENEMENT_ID, -1);
        if (evenementId <= 0) {
            Toast.makeText(this, R.string.erreur_identifiant_invalide, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        sessionManager = new SessionManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_detail);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutContenu = findViewById(R.id.layout_detail_contenu);
        progressBar = findViewById(R.id.progress_detail);
        tvCategorie = findViewById(R.id.tv_detail_categorie);
        tvStatut = findViewById(R.id.tv_detail_statut);
        tvPlacesBadge = findViewById(R.id.tv_detail_places_badge);
        tvTitre = findViewById(R.id.tv_detail_titre);
        tvDateDebut = findViewById(R.id.tv_detail_date_debut);
        tvDateFin = findViewById(R.id.tv_detail_date_fin);
        tvLieu = findViewById(R.id.tv_detail_lieu);
        tvCapacite = findViewById(R.id.tv_detail_capacite);
        tvOrganisateur = findViewById(R.id.tv_detail_organisateur);
        tvDescription = findViewById(R.id.tv_detail_description);
        btnInscrire = findViewById(R.id.btn_inscrire);

        btnInscrire.setOnClickListener(v -> inscrireEvenement());
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerDetail();
    }

    private void chargerDetail() {
        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getService(this)
                .getEvenement(evenementId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<EvenementResponse> call,
                            @NonNull Response<EvenementResponse> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            afficherEvenement(response.body());
                        } else {
                            ApiErrorParser.handleErrorResponse(
                                    EvenementDetailActivity.this, response, false);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EvenementResponse> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        ApiErrorParser.handleNetworkFailure(EvenementDetailActivity.this);
                    }
                });
    }

    private void afficherEvenement(EvenementResponse event) {
        layoutContenu.setVisibility(View.VISIBLE);

        tvCategorie.setText(event.getCategorie() != null ? event.getCategorie() : "");
        StatusBadgeHelper.applyEvenementStatus(tvStatut, event.getStatut());
        StatusBadgeHelper.applyPlacesRestantes(tvPlacesBadge, event.getPlacesRestantes());

        tvTitre.setText(event.getTitre());
        tvDateDebut.setText(DateUtils.formatForDisplay(event.getDateDebut()));
        tvDateFin.setText(DateUtils.formatForDisplay(event.getDateFin()));
        tvLieu.setText(event.getLieu());
        tvCapacite.setText(getString(
                R.string.detail_capacite_format,
                event.getPlacesRestantes(),
                event.getCapacite() != null ? event.getCapacite() : 0));
        tvOrganisateur.setText(event.getOrganisateur() != null ? event.getOrganisateur() : "");

        String desc = event.getDescription();
        if (desc == null || desc.trim().isEmpty()) {
            tvDescription.setText(R.string.detail_aucune_description);
        } else {
            tvDescription.setText(desc);
        }

        if (sessionManager.isEtudiant()) {
            btnInscrire.setVisibility(View.VISIBLE);
            boolean estPublie = "PUBLIE".equals(event.getStatut());
            boolean placesDisponibles = event.getPlacesRestantes() > 0;
            boolean actif = estPublie && placesDisponibles;

            btnInscrire.setEnabled(actif);
            if (!estPublie) {
                btnInscrire.setText(R.string.detail_evenement_non_disponible);
            } else if (!placesDisponibles) {
                btnInscrire.setText(R.string.evenements_complet);
            } else {
                btnInscrire.setText(R.string.detail_btn_inscrire);
            }
        } else {
            btnInscrire.setVisibility(View.GONE);
        }
    }

    private void inscrireEvenement() {
        progressBar.setVisibility(View.VISIBLE);
        btnInscrire.setEnabled(false);

        ApiClient.getService(this)
                .inscrireEvenement(evenementId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<InscriptionResponse> call,
                            @NonNull Response<InscriptionResponse> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful()) {
                            Toast.makeText(
                                    EvenementDetailActivity.this,
                                    R.string.detail_inscription_succes,
                                    Toast.LENGTH_LONG).show();
                            chargerDetail();
                        } else {
                            boolean redirected = ApiErrorParser.handleErrorResponse(
                                    EvenementDetailActivity.this, response, true);
                            if (!redirected) {
                                chargerDetail();
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<InscriptionResponse> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        btnInscrire.setEnabled(true);
                        ApiErrorParser.handleNetworkFailure(EvenementDetailActivity.this);
                    }
                });
    }
}
