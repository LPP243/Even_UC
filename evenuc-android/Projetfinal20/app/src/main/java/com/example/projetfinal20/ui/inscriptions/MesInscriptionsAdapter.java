package com.example.projetfinal20.ui.inscriptions;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetfinal20.R;
import com.example.projetfinal20.model.InscriptionResponse;
import com.example.projetfinal20.utils.DateUtils;
import com.example.projetfinal20.utils.StatusBadgeHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MesInscriptionsAdapter extends RecyclerView.Adapter<MesInscriptionsAdapter.ViewHolder> {

    public interface OnInscriptionActionListener {
        void onOpenEvenement(InscriptionResponse inscription);

        void onAnnulerClick(InscriptionResponse inscription);
    }

    private final List<InscriptionResponse> items = new ArrayList<>();
    private final OnInscriptionActionListener listener;

    public MesInscriptionsAdapter(OnInscriptionActionListener listener) {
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
                .inflate(R.layout.item_inscription, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InscriptionResponse item = items.get(position);
        holder.tvTitre.setText(item.getTitre());
        holder.tvDate.setText(DateUtils.formatForDisplay(item.getDateDebut()));
        holder.tvLieu.setText(item.getLieu());
        StatusBadgeHelper.applyInscriptionStatus(holder.tvStatut, item.getStatut());

        boolean statutAnnulable = "EN_ATTENTE".equals(item.getStatut())
                || "CONFIRMEE".equals(item.getStatut());
        boolean pasEncoreCommence = DateUtils.isEventNotStartedYet(item.getDateDebut());
        boolean afficherAnnuler = statutAnnulable && pasEncoreCommence;

        holder.btnAnnuler.setVisibility(afficherAnnuler ? View.VISIBLE : View.GONE);
        holder.btnAnnuler.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAnnulerClick(item);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOpenEvenement(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitre;
        final TextView tvStatut;
        final TextView tvDate;
        final TextView tvLieu;
        final MaterialButton btnAnnuler;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitre = itemView.findViewById(R.id.tv_ins_titre);
            tvStatut = itemView.findViewById(R.id.tv_ins_statut);
            tvDate = itemView.findViewById(R.id.tv_ins_date);
            tvLieu = itemView.findViewById(R.id.tv_ins_lieu);
            btnAnnuler = itemView.findViewById(R.id.btn_ins_annuler);
        }
    }
}
