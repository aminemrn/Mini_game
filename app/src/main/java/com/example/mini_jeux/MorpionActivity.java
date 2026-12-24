package com.example.mini_jeux;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * F2 - Morpion : grille 3x3, mode "à deux" ou "contre l'ordinateur",
 * détection de la victoire / du match nul, puis envoi vers ResultatActivity.
 */
public class MorpionActivity extends AppCompatActivity {

    private static final String TAG = "MorpionActivity";

    // ===== Clés des extras (à utiliser aussi dans ResultatActivity) =====
    public static final String EXTRA_JEU = "jeu";           // String : "Morpion"
    public static final String EXTRA_RESULTAT = "resultat"; // String : "Victoire" / "Défaite" / "Match nul"
    public static final String EXTRA_SCORE = "score";       // int    : 10 victoire, 5 nul, 0 défaite
    public static final String EXTRA_DETAILS = "details";   // String (optionnel) : ex. "Joueur X"
    public static final String NOM_JEU = "Morpion";

    // Les 8 lignes gagnantes (indices des cases 0..8)
    private static final int[][] LIGNES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},   // horizontales
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},   // verticales
            {0, 4, 8}, {2, 4, 6}               // diagonales
    };

    // ===== Vues =====
    private final Button[] cases = new Button[9];
    private TextView tvStatut;
    private RadioGroup rgMode;

    // ===== État du jeu =====
    private char[] grille = new char[9];   // ' ' = vide, 'X' ou 'O'
    private char joueurCourant = 'X';
    private boolean modeOrdinateur = true;
    private boolean partieTerminee = false;
    private String resultat = "";
    private int score = 0;
    private String details = "";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_morpion);
        Log.d(TAG, "onCreate");

        // --- findViewById ---
        int[] ids = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8};
        for (int i = 0; i < 9; i++) {
            cases[i] = findViewById(ids[i]);
        }
        tvStatut = findViewById(R.id.tvStatut);
        rgMode = findViewById(R.id.rgMode);
        Button btnNouvelle = findViewById(R.id.btnNouvellePartie);
        Button btnMenu = findViewById(R.id.btnMenu);

        // --- Intent reçu (ex. depuis "Rejouer" de ResultatActivity) ---
        Intent intentRecu = getIntent();
        if (savedInstanceState == null && intentRecu != null) {
            String jeu = intentRecu.getStringExtra(EXTRA_JEU);   // peut être null
            if (jeu != null) {
                Toast.makeText(this, getString(R.string.rejouer_toast, jeu),
                        Toast.LENGTH_SHORT).show();
            }
        }

        // --- Restauration de l'état après rotation d'écran ---
        if (savedInstanceState != null) {
            grille = savedInstanceState.getCharArray("grille");
            joueurCourant = savedInstanceState.getChar("joueur", 'X');
            modeOrdinateur = savedInstanceState.getBoolean("modeOrdi", true);
            partieTerminee = savedInstanceState.getBoolean("terminee", false);
            resultat = savedInstanceState.getString("resultat", "");
            score = savedInstanceState.getInt("score", 0);
            details = savedInstanceState.getString("details", "");
            rgMode.check(modeOrdinateur ? R.id.rbOrdinateur : R.id.rbDeuxJoueurs);
        } else {
            Arrays.fill(grille, ' ');
        }

        // --- Listeners (posés APRÈS la restauration pour ne pas relancer une partie) ---
        for (int i = 0; i < 9; i++) {
            final int index = i;
            cases[i].setOnClickListener(v -> onCaseCliquee(index));
        }

        rgMode.setOnCheckedChangeListener((group, checkedId) -> {
            modeOrdinateur = (checkedId == R.id.rbOrdinateur);
            nouvellePartie(); // changer de mode recommence la partie
        });

        btnNouvelle.setOnClickListener(v -> nouvellePartie());
        btnMenu.setOnClickListener(v -> finish()); // retour au menu (MainActivity dessous dans la pile)

        rafraichirAffichage();

        // Si on a tourné l'écran pendant l'attente avant ResultatActivity, on relance l'envoi
        if (partieTerminee) {
            programmerEnvoiResultat();
        }
    }

    // ================= Logique de jeu =================

    private void onCaseCliquee(int index) {
        if (partieTerminee) {
            Toast.makeText(this, R.string.partie_terminee, Toast.LENGTH_SHORT).show();
            return;
        }
        if (grille[index] != ' ') {
            Toast.makeText(this, R.string.case_occupee, Toast.LENGTH_SHORT).show();
            return;
        }
        // En mode ordinateur, l'humain joue uniquement X
        if (modeOrdinateur && joueurCourant != 'X') {
            return;
        }
        jouerCoup(index);
    }

    /** Place le symbole du joueur courant puis vérifie la fin de partie. */
    private void jouerCoup(int index) {
        grille[index] = joueurCourant;

        char gagnant = trouverGagnant();
        if (gagnant != ' ') {
            terminerAvecGagnant(gagnant);
        } else if (grillePleine()) {
            terminerPartie(getString(R.string.match_nul), "Match nul", 5, "");
        } else {
            joueurCourant = (joueurCourant == 'X') ? 'O' : 'X';
            rafraichirAffichage();
            if (modeOrdinateur && joueurCourant == 'O') {
                jouerCoup(choisirCoupOrdinateur()); // l'ordinateur joue 'O'
            }
        }
    }

    private void terminerAvecGagnant(char gagnant) {
        if (modeOrdinateur) {
            if (gagnant == 'X') {
                terminerPartie(getString(R.string.victoire_vous), "Victoire", 10, "Joueur");
            } else {
                terminerPartie(getString(R.string.defaite_ordi), "Défaite", 0, "Ordinateur");
            }
        } else {
            terminerPartie(getString(R.string.victoire_joueur, String.valueOf(gagnant)),
                    "Victoire", 10, "Joueur " + gagnant);
        }
    }

    private void terminerPartie(String message, String res, int sc, String det) {
        partieTerminee = true;
        resultat = res;
        score = sc;
        details = det;
        rafraichirAffichage();
        tvStatut.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        programmerEnvoiResultat();
    }

    /** Petit délai pour laisser voir le dernier coup avant d'ouvrir ResultatActivity. */
    private void programmerEnvoiResultat() {
        handler.postDelayed(this::ouvrirResultat, 1200);
    }

    /** Intent explicite vers ResultatActivity avec les extras (putExtra). */
    private void ouvrirResultat() {
        Intent intent = new Intent(MorpionActivity.this, ResultatActivity.class);
        intent.putExtra(EXTRA_JEU, NOM_JEU);
        intent.putExtra(EXTRA_RESULTAT, resultat);
        intent.putExtra(EXTRA_SCORE, score);
        intent.putExtra(EXTRA_DETAILS, details);
        // Les points ne comptent que contre l'ordinateur
        intent.putExtra("comptePoints", modeOrdinateur);
        startActivity(intent);
        finish(); // évite d'empiler une 2e MorpionActivity lors de "Rejouer"
    }

    private void nouvellePartie() {
        handler.removeCallbacksAndMessages(null); // annule un envoi en attente
        Arrays.fill(grille, ' ');
        joueurCourant = 'X';
        partieTerminee = false;
        resultat = "";
        score = 0;
        details = "";
        rafraichirAffichage();
    }

    /** Retourne 'X' ou 'O' si une ligne est complète, sinon ' '. */
    private char trouverGagnant() {
        for (int[] l : LIGNES) {
            char c = grille[l[0]];
            if (c != ' ' && c == grille[l[1]] && c == grille[l[2]]) {
                return c;
            }
        }
        return ' ';
    }

    private boolean grillePleine() {
        for (char c : grille) {
            if (c == ' ') return false;
        }
        return true;
    }

    // ================= Ordinateur =================

    /** 1) gagner  2) bloquer X  3) centre  4) case libre au hasard. */
    private int choisirCoupOrdinateur() {
        int coup = trouverCoupDeux('O');
        if (coup != -1) return coup;
        coup = trouverCoupDeux('X');
        if (coup != -1) return coup;
        if (grille[4] == ' ') return 4;

        ArrayList<Integer> libres = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (grille[i] == ' ') libres.add(i);
        }
        return libres.get(random.nextInt(libres.size()));
    }

    /** Cherche une ligne où 'joueur' a 2 symboles et la 3e case est vide. */
    private int trouverCoupDeux(char joueur) {
        for (int[] l : LIGNES) {
            int nbJoueur = 0, indexVide = -1;
            for (int idx : l) {
                if (grille[idx] == joueur) nbJoueur++;
                else if (grille[idx] == ' ') indexVide = idx;
            }
            if (nbJoueur == 2 && indexVide != -1) return indexVide;
        }
        return -1;
    }

    // ================= Affichage =================

    private void rafraichirAffichage() {
        for (int i = 0; i < 9; i++) {
            char c = grille[i];
            cases[i].setText(c == ' ' ? "" : String.valueOf(c));
            if (c == 'X') {
                cases[i].setTextColor(getResources().getColor(R.color.couleur_x, getTheme()));
            } else if (c == 'O') {
                cases[i].setTextColor(getResources().getColor(R.color.couleur_o, getTheme()));
            }
        }
        if (!partieTerminee) {
            if (modeOrdinateur) {
                tvStatut.setText(R.string.tour_vous);
            } else {
                tvStatut.setText(getString(R.string.tour_joueur, String.valueOf(joueurCourant)));
            }
        }
    }

    // ================= Cycle de vie / état =================

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharArray("grille", grille);
        outState.putChar("joueur", joueurCourant);
        outState.putBoolean("modeOrdi", modeOrdinateur);
        outState.putBoolean("terminee", partieTerminee);
        outState.putString("resultat", resultat);
        outState.putInt("score", score);
        outState.putString("details", details);
    }

    @Override protected void onStart()   { super.onStart();   Log.d(TAG, "onStart"); }
    @Override protected void onResume()  { super.onResume();  Log.d(TAG, "onResume"); }
    @Override protected void onPause()   { super.onPause();   Log.d(TAG, "onPause"); }
    @Override protected void onStop()    { super.onStop();    Log.d(TAG, "onStop"); }
    @Override protected void onRestart() { super.onRestart(); Log.d(TAG, "onRestart"); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        handler.removeCallbacksAndMessages(null); // évite un startActivity sur une Activity détruite
    }
}
