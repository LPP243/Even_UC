package com.example.projetfinal20.ui.evenements;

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

import java.util.ArrayList;
import java.util.List;

public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.ViewHolder> {

    public interface OnEvenementClickListener {
        void onEvenementClick(EvenementResponse evenement);
    }

    private final List<EvenementResponse> items = new ArrayList<>();
    private final OnEvenementClickListener listener;

    public EvenementAdapter(OnEvenementClickListener listener) {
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
                .inflate(R.layout.item_evenement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EvenementResponse item = items.get(position);
        holder.tvCategorie.setText(item.getCategorie() != null ? item.getCategorie() : "");
        holder.tvTitre.setText(item.getTitre());
        holder.tvDate.setText(DateUtils.formatForDisplay(item.getDateDebut()));
        holder.tvLieu.setText(item.getLieu());
        StatusBadgeHelper.applyPlacesRestantes(holder.tvPlaces, item.getPlacesRestantes());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEvenementClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategorie;
        final TextView tvPlaces;
        final TextView tvTitre;
        final TextView tvDate;
        final TextView tvLieu;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategorie = itemView.findViewById(R.id.tv_item_categorie);
            tvPlaces = itemView.findViewById(R.id.tv_item_places);
            tvTitre = itemView.findViewById(R.id.tv_item_titre);
            tvDate = itemView.findViewById(R.id.tv_item_date);
            tvLieu = itemView.findViewById(R.id.tv_item_lieu);
        }
    }
}
