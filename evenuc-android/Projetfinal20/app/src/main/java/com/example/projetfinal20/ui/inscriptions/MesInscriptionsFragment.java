package com.example.projetfinal20.ui.inscriptions;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.InscriptionResponse;
import com.example.projetfinal20.model.StatutInscriptionRequest;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.ui.evenements.EvenementDetailActivity;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MesInscriptionsFragment extends Fragment {

    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvVide;
    private MesInscriptionsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mes_inscriptions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        swipeRefreshLayout = view.findViewById(R.id.swipe_inscriptions);
        progressBar = view.findViewById(R.id.progress_inscriptions);
        tvVide = view.findViewById(R.id.tv_inscriptions_vide);

        RecyclerView recyclerView = view.findViewById(R.id.rv_inscriptions);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MesInscriptionsAdapter(new MesInscriptionsAdapter.OnInscriptionActionListener() {
            @Override
            public void onOpenEvenement(InscriptionResponse inscription) {
                if (inscription.getEvenementId() == null) {
                    return;
                }
                Intent intent = new Intent(requireContext(), EvenementDetailActivity.class);
                intent.putExtra(
                        EvenementDetailActivity.EXTRA_EVENEMENT_ID,
                        inscription.getEvenementId());
                startActivity(intent);
            }

            @Override
            public void onAnnulerClick(InscriptionResponse inscription) {
                confirmerAnnulation(inscription);
            }
        });
        recyclerView.setAdapter(adapter);

        swipeRefreshLayout.setOnRefreshListener(() -> chargerMesInscriptions(true));
    }

    @Override
    public void onResume() {
        super.onResume();
        chargerMesInscriptions(false);
    }

    private void chargerMesInscriptions(boolean depuisSwipe) {
        if (!depuisSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        ApiClient.getService(requireContext())
                .getMesInscriptions()
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<List<InscriptionResponse>> call,
                            @NonNull Response<List<InscriptionResponse>> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null) {
                            List<InscriptionResponse> liste = response.body();
                            adapter.setInscriptions(liste);
                            tvVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<InscriptionResponse>> call,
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

    private void confirmerAnnulation(InscriptionResponse inscription) {
        if (inscription.getId() == null) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.mes_inscriptions_confirm_titre)
                .setMessage(getString(R.string.mes_inscriptions_confirm_message, inscription.getTitre()))
                .setPositiveButton(R.string.action_oui, (dialog, which) -> annulerInscription(inscription.getId()))
                .setNegativeButton(R.string.action_non, null)
                .show();
    }

    private void annulerInscription(int inscriptionId) {
        progressBar.setVisibility(View.VISIBLE);

        ApiClient.getService(requireContext())
                .changerStatutInscription(inscriptionId, new StatutInscriptionRequest("ANNULEE"))
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<InscriptionResponse> call,
                            @NonNull Response<InscriptionResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful()) {
                            Toast.makeText(
                                    requireContext(),
                                    R.string.mes_inscriptions_annulee_succes,
                                    Toast.LENGTH_SHORT).show();
                            chargerMesInscriptions(false);
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<InscriptionResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }
}
