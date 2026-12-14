package com.example.projetfinal20.ui.evenements;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.CategorieResponse;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EvenementsFragment extends Fragment {

    private static final long SEARCH_DEBOUNCE_MS = 350L;

    private TextInputEditText etRecherche;
    private Spinner spinnerCategorie;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvVide;

    private EvenementAdapter adapter;
    private final List<CategorieResponse> categories = new ArrayList<>();
    private ArrayAdapter<CategorieResponse> categorieAdapter;

    private Integer selectedCategorieId = null;
    private boolean categoriesChargees = false;
    private boolean spinnerPret = false;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_evenements, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etRecherche = view.findViewById(R.id.et_recherche);
        spinnerCategorie = view.findViewById(R.id.spinner_categorie);
        swipeRefreshLayout = view.findViewById(R.id.swipe_evenements);
        progressBar = view.findViewById(R.id.progress_evenements);
        tvVide = view.findViewById(R.id.tv_evenements_vide);

        RecyclerView recyclerView = view.findViewById(R.id.rv_evenements);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new EvenementAdapter(this::ouvrirDetailEvenement);
        recyclerView.setAdapter(adapter);

        categories.clear();
        categories.add(new CategorieResponse(null, getString(R.string.evenements_categorie_toutes)));
        categorieAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories);
        categorieAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(categorieAdapter);

        spinnerCategorie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!spinnerPret) {
                    spinnerPret = true;
                    return;
                }
                if (position >= 0 && position < categories.size()) {
                    Integer nouveauId = categories.get(position).getId();
                    if ((nouveauId == null && selectedCategorieId != null)
                            || (nouveauId != null && !nouveauId.equals(selectedCategorieId))) {
                        selectedCategorieId = nouveauId;
                        chargerEvenements(false);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        etRecherche.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                annulerDebounce();
                chargerEvenements(false);
                return true;
            }
            return false;
        });

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                annulerDebounce();
                searchRunnable = () -> chargerEvenements(false);
                searchHandler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_MS);
            }
        });

        swipeRefreshLayout.setOnRefreshListener(() -> chargerEvenements(true));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!categoriesChargees) {
            chargerCategories();
        }
        chargerEvenements(false);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        annulerDebounce();
    }

    private void annulerDebounce() {
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
            searchRunnable = null;
        }
    }

    private void chargerCategories() {
        ApiClient.getService(requireContext())
                .getCategories()
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<List<CategorieResponse>> call,
                            @NonNull Response<List<CategorieResponse>> response) {
                        if (!isAdded()) {
                            return;
                        }
                        if (response.isSuccessful() && response.body() != null) {
                            categoriesChargees = true;
                            categories.clear();
                            categories.add(new CategorieResponse(
                                    null,
                                    getString(R.string.evenements_categorie_toutes)));
                            categories.addAll(response.body());
                            categorieAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<CategorieResponse>> call, @NonNull Throwable t) {
                        // L'erreur réseau est déjà affichée par chargerEvenements()
                    }
                });
    }

    private void chargerEvenements(boolean depuisSwipe) {
        if (!depuisSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        String texteRecherche = etRecherche.getText() != null
                ? etRecherche.getText().toString().trim()
                : "";
        String queryRecherche = texteRecherche.isEmpty() ? null : texteRecherche;

        ApiClient.getService(requireContext())
                .getEvenements(selectedCategorieId, queryRecherche)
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
                            ApiErrorParser.handleErrorResponse(requireContext(), response, false);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<EvenementResponse>> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void ouvrirDetailEvenement(EvenementResponse evenement) {
        if (evenement.getId() == null) {
            return;
        }
        Intent intent = new Intent(requireContext(), EvenementDetailActivity.class);
        intent.putExtra(EvenementDetailActivity.EXTRA_EVENEMENT_ID, evenement.getId());
        startActivity(intent);
    }
}
