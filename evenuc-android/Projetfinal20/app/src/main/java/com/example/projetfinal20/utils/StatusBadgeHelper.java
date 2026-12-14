package com.example.projetfinal20.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.projetfinal20.R;

public final class StatusBadgeHelper {

    private StatusBadgeHelper() {
    }

    public static void applyInscriptionStatus(TextView badgeView, String statut) {
        Context context = badgeView.getContext();
        int labelRes;
        @ColorRes int colorRes;

        if ("EN_ATTENTE".equals(statut)) {
            labelRes = R.string.statut_en_attente;
            colorRes = R.color.statut_en_attente;
        } else if ("CONFIRMEE".equals(statut)) {
            labelRes = R.string.statut_confirmee;
            colorRes = R.color.statut_confirmee;
        } else if ("REFUSEE".equals(statut)) {
            labelRes = R.string.statut_refusee;
            colorRes = R.color.statut_refusee;
        } else if ("ANNULEE".equals(statut)) {
            labelRes = R.string.statut_annulee;
            colorRes = R.color.statut_annulee;
        } else if ("PRESENT".equals(statut)) {
            labelRes = R.string.statut_present;
            colorRes = R.color.statut_present;
        } else if ("ABSENT".equals(statut)) {
            labelRes = R.string.statut_absent;
            colorRes = R.color.statut_absent;
        } else {
            badgeView.setText(statut != null ? statut : "");
            tintBadge(badgeView, R.color.statut_annulee);
            return;
        }

        badgeView.setText(context.getString(labelRes));
        tintBadge(badgeView, colorRes);
    }

    public static void applyEvenementStatus(TextView badgeView, String statut) {
        Context context = badgeView.getContext();
        int labelRes;
        @ColorRes int colorRes;

        if ("PUBLIE".equals(statut)) {
            labelRes = R.string.statut_publie;
            colorRes = R.color.statut_publie;
        } else if ("ANNULE".equals(statut)) {
            labelRes = R.string.statut_annule;
            colorRes = R.color.statut_annule;
        } else if ("TERMINE".equals(statut)) {
            labelRes = R.string.statut_termine;
            colorRes = R.color.statut_termine;
        } else {
            badgeView.setText(statut != null ? statut : "");
            tintBadge(badgeView, R.color.statut_termine);
            return;
        }

        badgeView.setText(context.getString(labelRes));
        tintBadge(badgeView, colorRes);
    }

    public static void applyPlacesRestantes(TextView badgeView, long placesRestantes) {
        Context context = badgeView.getContext();
        if (placesRestantes <= 0) {
            badgeView.setText(context.getString(R.string.evenements_complet));
            tintBadge(badgeView, R.color.badge_complet);
        } else if (placesRestantes == 1) {
            badgeView.setText(context.getString(R.string.evenements_une_place_restante));
            tintBadge(badgeView, R.color.badge_places_dispo);
        } else {
            badgeView.setText(context.getString(R.string.evenements_places_restantes, placesRestantes));
            tintBadge(badgeView, R.color.badge_places_dispo);
        }
    }

    public static String getInscriptionStatusLabel(Context context, String statut) {
        if ("EN_ATTENTE".equals(statut)) return context.getString(R.string.statut_en_attente);
        if ("CONFIRMEE".equals(statut)) return context.getString(R.string.statut_confirmee);
        if ("REFUSEE".equals(statut)) return context.getString(R.string.statut_refusee);
        if ("ANNULEE".equals(statut)) return context.getString(R.string.statut_annulee);
        if ("PRESENT".equals(statut)) return context.getString(R.string.statut_present);
        if ("ABSENT".equals(statut)) return context.getString(R.string.statut_absent);
        return statut != null ? statut : "";
    }

    private static void tintBadge(TextView badgeView, @ColorRes int colorRes) {
        int color = ContextCompat.getColor(badgeView.getContext(), colorRes);
        badgeView.setBackgroundResource(R.drawable.bg_badge);
        ViewCompat.setBackgroundTintList(badgeView, ColorStateList.valueOf(color));
        badgeView.setTextColor(ContextCompat.getColor(badgeView.getContext(), R.color.white));
    }
}
