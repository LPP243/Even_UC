package com.example.projetfinal20.ui.organisateur;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MesEvenementsFragment extends Fragment {

    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvVide;
    private MesEvenementsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mes_evenements, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefreshLayout = view.findViewById(R.id.swipe_mes_evenements);
        progressBar = view.findViewById(R.id.progress_mes_evenements);
        tvVide = view.findViewById(R.id.tv_mes_evenements_vide);
        FloatingActionButton fabCreer = view.findViewById(R.id.fab_creer_evenement);

        RecyclerView recyclerView = view.findViewById(R.id.rv_mes_evenements);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MesEvenementsAdapter(new MesEvenementsAdapter.OnOrganisateurEvenementActionListener() {
            @Override
            public void onModifierClick(EvenementResponse evenement) {
                if (evenement.getId() == null) {
                    return;
                }
                Intent intent = new Intent(requireContext(), EvenementFormActivity.class);
                intent.putExtra(EvenementFormActivity.EXTRA_EVENEMENT_ID, evenement.getId());
                startActivity(intent);
            }

            @Override
            public void onInscritsClick(EvenementResponse evenement) {
                if (evenement.getId() == null) {
                    return;
                }
                Intent intent = new Intent(requireContext(), GestionInscritsActivity.class);
                intent.putExtra(GestionInscritsActivity.EXTRA_EVENEMENT_ID, evenement.getId());
                intent.putExtra(GestionInscritsActivity.EXTRA_EVENEMENT_TITRE, evenement.getTitre());
                startActivity(intent);
            }
        });
        recyclerView.setAdapter(adapter);

        fabCreer.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EvenementFormActivity.class);
            startActivity(intent);
        });

        swipeRefreshLayout.setOnRefreshListener(() -> chargerMesEvenements(true));
    }

    @Override
    public void onResume() {
        super.onResume();
        chargerMesEvenements(false);
    }

    private void chargerMesEvenements(boolean depuisSwipe) {
        if (!depuisSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getService(requireContext())
                .getMesEvenementsOrganisateur()
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<List<EvenementResponse>> call,
                            @NonNull Response<List<EvenementResponse>> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null) {
                            List<EvenementResponse> liste = response.body();
                            adapter.setEvenements(liste);
                            tvVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<EvenementResponse>> call,
                            @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }
}
