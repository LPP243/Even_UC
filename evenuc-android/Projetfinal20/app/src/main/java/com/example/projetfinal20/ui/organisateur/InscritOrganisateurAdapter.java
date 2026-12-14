package com.example.projetfinal20.ui.organisateur;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.InscriptionResponse;
import com.example.projetfinal20.utils.StatusBadgeHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class InscritOrganisateurAdapter extends RecyclerView.Adapter<InscritOrganisateurAdapter.ViewHolder> {

    public interface OnStatutChangeListener {
        void onChangerStatut(InscriptionResponse inscription, String nouveauStatut);
    }

    private final List<InscriptionResponse> items = new ArrayList<>();
    private final OnStatutChangeListener listener;

    public InscritOrganisateurAdapter(OnStatutChangeListener listener) {
        this.listener = listener;
    }

    public void setInscriptions(List<InscriptionResponse> inscriptions) {
        items.clear();
        if (inscriptions != null) {
            items.addAll(inscriptions);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inscrit_organisateur, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InscriptionResponse item = items.get(position);
        holder.tvNom.setText(item.getNomEtudiant() != null ? item.getNomEtudiant() : "");
        holder.tvCourriel.setText(item.getCourrielEtudiant() != null ? item.getCourrielEtudiant() : "");
        StatusBadgeHelper.applyInscriptionStatus(holder.tvStatut, item.getStatut());

        String statut = item.getStatut();
        if ("EN_ATTENTE".equals(statut)) {
            holder.layoutActionsAttente.setVisibility(View.VISIBLE);
            holder.layoutActionsPresence.setVisibility(View.GONE);
        } else if ("CONFIRMEE".equals(statut)) {
            holder.layoutActionsAttente.setVisibility(View.GONE);
            holder.layoutActionsPresence.setVisibility(View.VISIBLE);
        } else {
            holder.layoutActionsAttente.setVisibility(View.GONE);
            holder.layoutActionsPresence.setVisibility(View.GONE);
        }

        holder.btnConfirmer.setOnClickListener(v -> notifierChangement(item, "CONFIRMEE"));
        holder.btnRefuser.setOnClickListener(v -> notifierChangement(item, "REFUSEE"));
        holder.btnPresent.setOnClickListener(v -> notifierChangement(item, "PRESENT"));
        holder.btnAbsent.setOnClickListener(v -> notifierChangement(item, "ABSENT"));
    }

    private void notifierChangement(InscriptionResponse item, String nouveauStatut) {
        if (listener != null) {
            listener.onChangerStatut(item, nouveauStatut);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNom;
        final TextView tvCourriel;
        final TextView tvStatut;
        final LinearLayout layoutActionsAttente;
        final LinearLayout layoutActionsPresence;
        final MaterialButton btnConfirmer;
        final MaterialButton btnRefuser;
        final MaterialButton btnPresent;
        final MaterialButton btnAbsent;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNom = itemView.findViewById(R.id.tv_inscrit_nom);
            tvCourriel = itemView.findViewById(R.id.tv_inscrit_courriel);
            tvStatut = itemView.findViewById(R.id.tv_inscrit_statut);
            layoutActionsAttente = itemView.findViewById(R.id.layout_actions_attente);
            layoutActionsPresence = itemView.findViewById(R.id.layout_actions_presence);
            btnConfirmer = itemView.findViewById(R.id.btn_confirmer);
            btnRefuser = itemView.findViewById(R.id.btn_refuser);
            btnPresent = itemView.findViewById(R.id.btn_present);
            btnAbsent = itemView.findViewById(R.id.btn_absent);
        }
    }
}
