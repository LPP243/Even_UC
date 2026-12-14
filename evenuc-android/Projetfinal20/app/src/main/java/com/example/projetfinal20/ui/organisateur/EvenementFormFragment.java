package com.example.projetfinal20.ui.organisateur;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.projetfinal20.MainActivity;
import com.example.projetfinal20.R;
import com.example.projetfinal20.model.CategorieResponse;
import com.example.projetfinal20.model.EvenementRequest;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.network.ApiClient;
import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.utils.DateUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EvenementFormFragment extends Fragment {

    private static final String ARG_EVENEMENT_ID = "arg_evenement_id";

    private int evenementId = -1;
    private boolean isModeEdition = false;

    private TextInputLayout tilTitre;
    private TextInputLayout tilLieu;
    private TextInputLayout tilCapacite;
    private TextInputEditText etTitre;
    private TextInputEditText etDescription;
    private TextInputEditText etLieu;
    private TextInputEditText etCapacite;
    private Spinner spinnerCategorie;
    private MaterialButton btnDateDebut;
    private MaterialButton btnDateFin;
    private ProgressBar progressBar;
    private MaterialButton btnSoumettre;
    private MaterialButton btnAnnulerEvenement;
    private MaterialButton btnSupprimerEvenement;

    private final List<CategorieResponse> categories = new ArrayList<>();
    private ArrayAdapter<CategorieResponse> categorieAdapter;

    private LocalDateTime dateDebutSelectionnee;
    private LocalDateTime dateFinSelectionnee;
    private Integer categorieIdAPreselectionner = null;

    public static EvenementFormFragment newInstance(int evenementId) {
        EvenementFormFragment fragment = new EvenementFormFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_EVENEMENT_ID, evenementId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_evenement_form, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            evenementId = getArguments().getInt(ARG_EVENEMENT_ID, -1);
            isModeEdition = evenementId > 0;
        }

        tilTitre = view.findViewById(R.id.til_form_titre);
        tilLieu = view.findViewById(R.id.til_form_lieu);
        tilCapacite = view.findViewById(R.id.til_form_capacite);
        etTitre = view.findViewById(R.id.et_form_titre);
        etDescription = view.findViewById(R.id.et_form_description);
        etLieu = view.findViewById(R.id.et_form_lieu);
        etCapacite = view.findViewById(R.id.et_form_capacite);
        spinnerCategorie = view.findViewById(R.id.spinner_form_categorie);
        btnDateDebut = view.findViewById(R.id.btn_form_date_debut);
        btnDateFin = view.findViewById(R.id.btn_form_date_fin);
        progressBar = view.findViewById(R.id.progress_form);
        btnSoumettre = view.findViewById(R.id.btn_form_soumettre);
        btnAnnulerEvenement = view.findViewById(R.id.btn_form_annuler_evenement);
        btnSupprimerEvenement = view.findViewById(R.id.btn_form_supprimer_evenement);

        categorieAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categories);
        categorieAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(categorieAdapter);

        btnDateDebut.setOnClickListener(v -> ouvrirSelecteurDateHeure(true));
        btnDateFin.setOnClickListener(v -> ouvrirSelecteurDateHeure(false));
        btnSoumettre.setOnClickListener(v -> soumettreFormulaire());

        if (isModeEdition) {
            btnSoumettre.setText(R.string.form_btn_enregistrer);
            btnAnnulerEvenement.setVisibility(View.VISIBLE);
            btnSupprimerEvenement.setVisibility(View.VISIBLE);
            btnAnnulerEvenement.setOnClickListener(v -> confirmerAnnulationEvenement());
            btnSupprimerEvenement.setOnClickListener(v -> confirmerSuppressionEvenement());
        } else {
            btnSoumettre.setText(R.string.form_btn_creer);
        }

        chargerCategories();
        if (isModeEdition) {
            chargerEvenementPourEdition();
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
                            categories.clear();
                            categories.addAll(response.body());
                            categorieAdapter.notifyDataSetChanged();
                            appliquerPreselectionCategorie();
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, false);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<CategorieResponse>> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void chargerEvenementPourEdition() {
        setChargement(true);
        ApiClient.getService(requireContext())
                .getEvenement(evenementId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<EvenementResponse> call,
                            @NonNull Response<EvenementResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful() && response.body() != null) {
                            preremplirFormulaire(response.body());
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EvenementResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void preremplirFormulaire(EvenementResponse event) {
        etTitre.setText(event.getTitre());
        etDescription.setText(event.getDescription());
        etLieu.setText(event.getLieu());
        if (event.getCapacite() != null) {
            etCapacite.setText(String.valueOf(event.getCapacite()));
        }

        dateDebutSelectionnee = DateUtils.parseApiDate(event.getDateDebut());
        if (dateDebutSelectionnee != null) {
            btnDateDebut.setText(DateUtils.formatForDisplay(dateDebutSelectionnee));
        }

        dateFinSelectionnee = DateUtils.parseApiDate(event.getDateFin());
        if (dateFinSelectionnee != null) {
            btnDateFin.setText(DateUtils.formatForDisplay(dateFinSelectionnee));
        }

        categorieIdAPreselectionner = event.getCategorieId();
        appliquerPreselectionCategorie();

        if ("ANNULE".equals(event.getStatut()) || "TERMINE".equals(event.getStatut())) {
            btnAnnulerEvenement.setVisibility(View.GONE);
        }
    }

    private void appliquerPreselectionCategorie() {
        if (categorieIdAPreselectionner == null || categories.isEmpty()) {
            return;
        }
        for (int i = 0; i < categories.size(); i++) {
            if (categorieIdAPreselectionner.equals(categories.get(i).getId())) {
                spinnerCategorie.setSelection(i);
                break;
            }
        }
    }

    private void ouvrirSelecteurDateHeure(boolean pourDebut) {
        LocalDateTime base = pourDebut
                ? (dateDebutSelectionnee != null ? dateDebutSelectionnee : LocalDateTime.now().plusDays(1))
                : (dateFinSelectionnee != null
                ? dateFinSelectionnee
                : (dateDebutSelectionnee != null ? dateDebutSelectionnee.plusHours(2) : LocalDateTime.now().plusDays(1).plusHours(2)));

        DatePickerDialog dateDialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, dayOfMonth) -> {
                    TimePickerDialog timeDialog = new TimePickerDialog(
                            requireContext(),
                            (timePicker, hourOfDay, minute) -> {
                                LocalDateTime selection = LocalDateTime.of(year, month + 1, dayOfMonth, hourOfDay, minute, 0);
                                if (pourDebut) {
                                    dateDebutSelectionnee = selection;
                                    btnDateDebut.setText(DateUtils.formatForDisplay(selection));
                                } else {
                                    dateFinSelectionnee = selection;
                                    btnDateFin.setText(DateUtils.formatForDisplay(selection));
                                }
                            },
                            base.getHour(),
                            base.getMinute(),
                            true);
                    timeDialog.show();
                },
                base.getYear(),
                base.getMonthValue() - 1,
                base.getDayOfMonth());
        dateDialog.show();
    }

    private void soumettreFormulaire() {
        tilTitre.setError(null);
        tilLieu.setError(null);
        tilCapacite.setError(null);

        String titre = getText(etTitre);
        String description = getText(etDescription);
        String lieu = getText(etLieu);
        String capaciteStr = getText(etCapacite);

        boolean valide = true;

        if (titre.isEmpty()) {
            tilTitre.setError(getString(R.string.form_err_titre_requis));
            valide = false;
        }

        if (lieu.isEmpty()) {
            tilLieu.setError(getString(R.string.form_err_lieu_requis));
            valide = false;
        }

        int capacite = 0;
        try {
            capacite = Integer.parseInt(capaciteStr);
            if (capacite <= 0) {
                tilCapacite.setError(getString(R.string.form_err_capacite_invalide));
                valide = false;
            }
        } catch (NumberFormatException e) {
            tilCapacite.setError(getString(R.string.form_err_capacite_invalide));
            valide = false;
        }

        if (!valide) {
            return;
        }

        Object selected = spinnerCategorie.getSelectedItem();
        if (!(selected instanceof CategorieResponse) || ((CategorieResponse) selected).getId() == null) {
            Toast.makeText(requireContext(), R.string.form_err_categorie_requise, Toast.LENGTH_SHORT).show();
            return;
        }
        Integer categorieId = ((CategorieResponse) selected).getId();

        if (dateDebutSelectionnee == null) {
            Toast.makeText(requireContext(), R.string.form_err_date_debut_requise, Toast.LENGTH_SHORT).show();
            return;
        }
        if (dateFinSelectionnee == null) {
            Toast.makeText(requireContext(), R.string.form_err_date_fin_requise, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!dateFinSelectionnee.isAfter(dateDebutSelectionnee)) {
            Toast.makeText(requireContext(), R.string.form_err_dates_ordre, Toast.LENGTH_SHORT).show();
            return;
        }

        EvenementRequest request = new EvenementRequest(
                titre,
                description,
                lieu,
                DateUtils.formatForApi(dateDebutSelectionnee),
                DateUtils.formatForApi(dateFinSelectionnee),
                capacite,
                categorieId);

        if (isModeEdition) {
            appelerModification(request);
        } else {
            appelerCreation(request);
        }
    }

    private void appelerCreation(EvenementRequest request) {
        setChargement(true);
        ApiClient.getService(requireContext())
                .creerEvenement(request)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<EvenementResponse> call,
                            @NonNull Response<EvenementResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful()) {
                            Toast.makeText(requireContext(), R.string.form_succes_creation, Toast.LENGTH_SHORT).show();
                            terminerApresAction();
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EvenementResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void appelerModification(EvenementRequest request) {
        setChargement(true);
        ApiClient.getService(requireContext())
                .modifierEvenement(evenementId, request)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<EvenementResponse> call,
                            @NonNull Response<EvenementResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful()) {
                            Toast.makeText(requireContext(), R.string.form_succes_modification, Toast.LENGTH_SHORT).show();
                            terminerApresAction();
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EvenementResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void confirmerAnnulationEvenement() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.form_confirm_annuler_titre)
                .setMessage(R.string.form_confirm_annuler_message)
                .setPositiveButton(R.string.action_oui, (dialog, which) -> appelerAnnulationEvenement())
                .setNegativeButton(R.string.action_non, null)
                .show();
    }

    private void appelerAnnulationEvenement() {
        setChargement(true);
        ApiClient.getService(requireContext())
                .annulerEvenement(evenementId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<EvenementResponse> call,
                            @NonNull Response<EvenementResponse> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful()) {
                            Toast.makeText(requireContext(), R.string.form_succes_annulation, Toast.LENGTH_SHORT).show();
                            terminerApresAction();
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<EvenementResponse> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void confirmerSuppressionEvenement() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.form_confirm_supprimer_titre)
                .setMessage(R.string.form_confirm_supprimer_message)
                .setPositiveButton(R.string.action_oui, (dialog, which) -> appelerSuppressionEvenement())
                .setNegativeButton(R.string.action_non, null)
                .show();
    }

    private void appelerSuppressionEvenement() {
        setChargement(true);
        ApiClient.getService(requireContext())
                .supprimerEvenement(evenementId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<Void> call,
                            @NonNull Response<Void> response) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);

                        if (response.isSuccessful()) {
                            Toast.makeText(requireContext(), R.string.form_succes_suppression, Toast.LENGTH_SHORT).show();
                            terminerApresAction();
                        } else {
                            ApiErrorParser.handleErrorResponse(requireContext(), response, true);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        if (!isAdded()) {
                            return;
                        }
                        setChargement(false);
                        ApiErrorParser.handleNetworkFailure(requireContext());
                    }
                });
    }

    private void terminerApresAction() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateToMesEvenements();
        } else if (getActivity() != null) {
            getActivity().finish();
        }
    }

    private void setChargement(boolean chargement) {
        progressBar.setVisibility(chargement ? View.VISIBLE : View.GONE);
        btnSoumettre.setEnabled(!chargement);
        btnAnnulerEvenement.setEnabled(!chargement);
        btnSupprimerEvenement.setEnabled(!chargement);
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
