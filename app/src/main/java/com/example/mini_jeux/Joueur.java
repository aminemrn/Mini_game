package com.example.mini_jeux;

import android.content.Context;

/** Nom du joueur actuel : petite préférence, donc SharedPreferences. */
final class Joueur {

    private static final String PREFS = "joueur";
    private static final String CLE_NOM = "nom";

    static String lireNom(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(CLE_NOM, context.getString(R.string.nom_defaut));
    }

    static void enregistrerNom(Context context, String nom) {
        nom = nom.trim();
        if (nom.isEmpty()) nom = context.getString(R.string.nom_defaut);
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(CLE_NOM, nom).apply();
    }
}
