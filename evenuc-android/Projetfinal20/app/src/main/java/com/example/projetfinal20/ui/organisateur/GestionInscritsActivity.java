package com.example.projetfinal20.ui.organisateur;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.model.InscriptionResponse;
import com.example.projetfinal20.model.StatutInscriptionRequest;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.utils.StatusBadgeHelper;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GestionInscritsActivity extends AppCompatActivity {

    public static final String EXTRA_EVENEMENT_ID = "extra_inscrits_evenement_id";
    public static final String EXTRA_EVENEMENT_TITRE = "extra_inscrits_evenement_titre";

    private int evenementId = -1;

    private TextView tvEventTitre;
    private TextView tvRemplissage;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvVide;
    private InscritOrganisateurAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_gestion_inscrits);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.inscrits_root), (v, insets) -> {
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

        MaterialToolbar toolbar = findViewById(R.id.toolbar_inscrits);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvEventTitre = findViewById(R.id.tv_inscrits_event_titre);
        tvRemplissage = findViewById(R.id.tv_inscrits_remplissage);
        swipeRefreshLayout = findViewById(R.id.swipe_gestion_inscrits);
        progressBar = findViewById(R.id.progress_gestion_inscrits);
        tvVide = findViewById(R.id.tv_gestion_inscrits_vide);

        String titreInitial = getIntent().getStringExtra(EXTRA_EVENEMENT_TITRE);
        if (titreInitial != null) {
            tvEventTitre.setText(titreInitial);
        }

        RecyclerView recyclerView = findViewById(R.id.rv_gestion_inscrits);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InscritOrganisateurAdapter(this::changerStatutInscription);
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(() -> chargerDonnees(true));
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerDonnees(false);
    }

    private void chargerDonnees(boolean depuisSwipe) {
        chargerEnTeteEvenement();
        chargerInscrits(depuisSwipe);
    }

    private void chargerEnTeteEvenement() {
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
                        if (response.isSuccessful() && response.body() != null) {
                            EvenementResponse event = response.body();
                            tvEventTitre.setText(event.getTitre());
                            int capacite = event.getCapacite() != null ? event.getCapacite() : 0;
                            long occupes = Math.max(0, capacite - event.getPlacesRestantes());
                            tvRemplissage.setText(getString(
                                    R.string.inscrits_remplissage_format,
                                    occupes,
                                    capacite));
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EvenementResponse> call, @NonNull Throwable t) {
                        // L'erreur réseau est déjà gérée par chargerInscrits()
                    }
                });
    }

    private void chargerInscrits(boolean depuisSwipe) {
        if (!depuisSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getService(this)
                .getInscritsEvenement(evenementId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<List<InscriptionResponse>> call,
                            @NonNull Response<List<InscriptionResponse>> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null) {
                            List<InscriptionResponse> liste = response.body();
                            adapter.setInscriptions(liste);
                            tvVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            ApiErrorParser.handleErrorResponse(
                                    GestionInscritsActivity.this, response, true);
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<InscriptionResponse>> call,
                            @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        ApiErrorParser.handleNetworkFailure(GestionInscritsActivity.this);
                    }
                });
    }

    private void changerStatutInscription(InscriptionResponse inscription, String nouveauStatut) {
        if (inscription.getId() == null) {
            return;
        }
        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getService(this)
                .changerStatutInscription(
                        inscription.getId(),
                        new StatutInscriptionRequest(nouveauStatut))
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
                            String libelle = StatusBadgeHelper.getInscriptionStatusLabel(
                                    GestionInscritsActivity.this, nouveauStatut);
                            Toast.makeText(
                                    GestionInscritsActivity.this,
                                    getString(R.string.inscrits_statut_mis_a_jour, libelle),
                                    Toast.LENGTH_SHORT).show();
                            chargerDonnees(false);
                        } else {
                            ApiErrorParser.handleErrorResponse(
                                    GestionInscritsActivity.this, response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<InscriptionResponse> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        ApiErrorParser.handleNetworkFailure(GestionInscritsActivity.this);
                    }
                });
    }
}
