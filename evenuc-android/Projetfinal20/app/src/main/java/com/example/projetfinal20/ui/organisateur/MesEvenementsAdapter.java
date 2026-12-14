package com.example.projetfinal20.ui.organisateur;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.EvenementResponse;
import com.example.projetfinal20.utils.DateUtils;
import com.example.projetfinal20.utils.StatusBadgeHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MesEvenementsAdapter extends RecyclerView.Adapter<MesEvenementsAdapter.ViewHolder> {

    public interface OnOrganisateurEvenementActionListener {
        void onModifierClick(EvenementResponse evenement);

        void onInscritsClick(EvenementResponse evenement);
    }

    private final List<EvenementResponse> items = new ArrayList<>();
    private final OnOrganisateurEvenementActionListener listener;

    public MesEvenementsAdapter(OnOrganisateurEvenementActionListener listener) {
        this.listener = listener;
    }

    public void setEvenements(List<EvenementResponse> evenements) {
        items.clear();
        if (evenements != null) {
            items.addAll(evenements);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_organisateur_evenement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EvenementResponse item = items.get(position);
        StatusBadgeHelper.applyEvenementStatus(holder.tvStatut, item.getStatut());

        int capacite = item.getCapacite() != null ? item.getCapacite() : 0;
        holder.tvConfirmes.setText(holder.itemView.getContext().getString(
                R.string.mes_evenements_confirmes_format,
                item.getInscritsConfirmes(),
                capacite));

        holder.tvTitre.setText(item.getTitre());
        holder.tvDate.setText(DateUtils.formatForDisplay(item.getDateDebut()));
        holder.tvLieu.setText(item.getLieu());

        holder.btnModifier.setOnClickListener(v -> {
            if (listener != null) {
                listener.onModifierClick(item);
            }
        });

        holder.btnInscrits.setOnClickListener(v -> {
            if (listener != null) {
                listener.onInscritsClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvStatut;
        final TextView tvConfirmes;
        final TextView tvTitre;
        final TextView tvDate;
        final TextView tvLieu;
        final MaterialButton btnModifier;
        final MaterialButton btnInscrits;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStatut = itemView.findViewById(R.id.tv_org_statut);
            tvConfirmes = itemView.findViewById(R.id.tv_org_confirmes);
            tvTitre = itemView.findViewById(R.id.tv_org_titre);
            tvDate = itemView.findViewById(R.id.tv_org_date);
            tvLieu = itemView.findViewById(R.id.tv_org_lieu);
            btnModifier = itemView.findViewById(R.id.btn_org_modifier);
            btnInscrits = itemView.findViewById(R.id.btn_org_inscrits);
        }
    }
}
