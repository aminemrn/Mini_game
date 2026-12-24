package com.example.mini_jeux;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * F4 - Jeux de logique : deux mini-jeux au choix.
 *  - Suite logique : trouver le terme suivant de 5 suites de nombres.
 *  - Mémoire de paires : retrouver les 6 paires parmi 12 cartes.
 * À la fin d'une partie, envoi vers ResultatActivity.
 */
public class LogiqueActivity extends AppCompatActivity {

    private static final String TAG = "LogiqueActivity";

    // ===== Clés des extras (mêmes clés que les autres jeux) =====
    public static final String EXTRA_JEU = "jeu";
    public static final String EXTRA_RESULTAT = "resultat";
    public static final String EXTRA_SCORE = "score";
    public static final String EXTRA_DETAILS = "details";
    public static final String EXTRA_MODE = "mode";       // "suite" ou "memoire"
    public static final String NOM_JEU = "Logique";
    public static final String MODE_SUITE = "suite";
    public static final String MODE_MEMOIRE = "memoire";

    // ================= Données : Suite logique =================

    private static final int NB_SUITES_PAR_PARTIE = 5;

    private static final String[] SUITES = {
            "2, 4, 6, 8, ?",
            "1, 3, 9, 27, ?",
            "1, 1, 2, 3, 5, 8, ?",
            "1, 4, 9, 16, ?",
            "5, 10, 20, 40, ?",
            "100, 90, 81, 73, ?",
            "2, 3, 5, 7, 11, ?",
            "3, 6, 12, 24, ?",
            "50, 45, 40, 35, ?",
            "1, 2, 4, 7, 11, ?"
    };

    private static final int[] REPONSES_SUITES = {
            10, 81, 13, 25, 80, 66, 13, 48, 30, 16
    };

    // ================= Données : Mémoire de paires =================

    private static final String[] SYMBOLES = {"🍎", "🍌", "🍇", "🍒", "🍓", "🍋"};
    private static final int NB_PAIRES = SYMBOLES.length;     // 6 paires
    private static final int NB_CARTES = NB_PAIRES * 2;       // 12 cartes
    private static final int NB_COLONNES = 3;                 // grille 4 x 3
    private static final long DELAI_RETOURNEMENT = 800;       // ms

    // ===== Vues =====
    private RadioGroup rgJeu;
    private TextView tvStatut;
    private LinearLayout panelSuite;
    private LinearLayout grilleMemoire;
    private TextView tvSuite;
    private EditText etReponseSuite;
    private final Button[] cartesVues = new Button[NB_CARTES];

    // ===== État commun =====
    private boolean modeMemoire = false;
    private boolean partieTerminee = false;
    private String resultat = "";
    private int score = 0;
    private String details = "";

    // ===== État : Suite logique =====
    private int[] ordreSuites = new int[NB_SUITES_PAR_PARTIE]; // indices tirés dans SUITES
    private int suiteCourante = 0;
    private int bonnesReponses = 0;

    // ===== État : Mémoire =====
    private int[] cartes = new int[NB_CARTES];           // indice du symbole de chaque carte
    private boolean[] trouvees = new boolean[NB_CARTES];
    private int premiereCarte = -1;
    private int secondeCarte = -1;
    private int coups = 0;
    private int pairesTrouvees = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_logique);
        final int marge = (int) (16 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left + marge, systemBars.top + marge,
                    systemBars.right + marge, systemBars.bottom + marge);
            return insets;
        });
        Log.d(TAG, "onCreate");

        // --- findViewById ---
        rgJeu = findViewById(R.id.rgJeuLogique);
        tvStatut = findViewById(R.id.tvStatutLogique);
        panelSuite = findViewById(R.id.panelSuite);
        grilleMemoire = findViewById(R.id.grilleMemoire);
        tvSuite = findViewById(R.id.tvSuite);
        etReponseSuite = findViewById(R.id.etReponseSuite);
        Button btnValider = findViewById(R.id.btnValiderSuite);
        Button btnNouvelle = findViewById(R.id.btnNouvelleLogique);
        Button btnMenu = findViewById(R.id.btnMenuLogique);

        creerGrilleMemoire();

        if (savedInstanceState != null) {
            // --- Restauration après rotation d'écran ---
            modeMemoire = savedInstanceState.getBoolean("modeMemoire", false);
            partieTerminee = savedInstanceState.getBoolean("terminee", false);
            resultat = savedInstanceState.getString("resultat", "");
            score = savedInstanceState.getInt("score", 0);
            details = savedInstanceState.getString("details", "");
            ordreSuites = savedInstanceState.getIntArray("ordreSuites");
            suiteCourante = savedInstanceState.getInt("suiteCourante", 0);
            bonnesReponses = savedInstanceState.getInt("bonnesReponses", 0);
            cartes = savedInstanceState.getIntArray("cartes");
            trouvees = savedInstanceState.getBooleanArray("trouvees");
            premiereCarte = savedInstanceState.getInt("premiereCarte", -1);
            coups = savedInstanceState.getInt("coups", 0);
            pairesTrouvees = savedInstanceState.getInt("paires", 0);
        } else {
            // --- Intent reçu (ex. "Rejouer" depuis ResultatActivity) ---
            Intent intentRecu = getIntent();
            if (intentRecu != null) {
                modeMemoire = MODE_MEMOIRE.equals(intentRecu.getStringExtra(EXTRA_MODE));
                String jeu = intentRecu.getStringExtra(EXTRA_JEU);
                if (jeu != null) {
                    Toast.makeText(this, getString(R.string.rejouer_toast, jeu),
                            Toast.LENGTH_SHORT).show();
                }
            }
            nouvelleSuite();
            nouveauMemoire();
        }
        rgJeu.check(modeMemoire ? R.id.rbMemoire : R.id.rbSuite);

        // --- Listeners (posés APRÈS la restauration) ---
        rgJeu.setOnCheckedChangeListener((group, checkedId) -> {
            modeMemoire = (checkedId == R.id.rbMemoire);
            nouvellePartie(); // changer de jeu recommence une partie
        });
        btnValider.setOnClickListener(v -> verifierSuite());
        etReponseSuite.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                verifierSuite();
                return true;
            }
            return false;
        });
        btnNouvelle.setOnClickListener(v -> nouvellePartie());
        btnMenu.setOnClickListener(v -> finish());

        rafraichirAffichage();

        // Rotation pendant l'attente avant ResultatActivity : on relance l'envoi
        if (partieTerminee) {
            programmerEnvoiResultat();
        }
    }

    // ================= Commun =================

    private void nouvellePartie() {
        handler.removeCallbacksAndMessages(null); // annule un retournement / envoi en attente
        partieTerminee = false;
        resultat = "";
        score = 0;
        details = "";
        if (modeMemoire) {
            nouveauMemoire();
        } else {
            nouvelleSuite();
        }
        rafraichirAffichage();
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

    private void programmerEnvoiResultat() {
        handler.postDelayed(this::ouvrirResultat, 1200);
    }

    /** Intent explicite vers ResultatActivity avec les extras. */
    private void ouvrirResultat() {
        Intent intent = new Intent(LogiqueActivity.this, ResultatActivity.class);
        intent.putExtra(EXTRA_JEU, NOM_JEU);
        intent.putExtra(EXTRA_RESULTAT, resultat);
        intent.putExtra(EXTRA_SCORE, score);
        intent.putExtra(EXTRA_DETAILS, details);
        intent.putExtra(EXTRA_MODE, modeMemoire ? MODE_MEMOIRE : MODE_SUITE);
        startActivity(intent);
        finish();
    }

    // ================= Suite logique =================

    /** Tire 5 suites différentes au hasard parmi la liste. */
    private void nouvelleSuite() {
        ArrayList<Integer> indices = new ArrayList<>();
        for (int i = 0; i < SUITES.length; i++) {
            indices.add(i);
        }
        Collections.shuffle(indices, random);
        for (int i = 0; i < NB_SUITES_PAR_PARTIE; i++) {
            ordreSuites[i] = indices.get(i);
        }
        suiteCourante = 0;
        bonnesReponses = 0;
        if (etReponseSuite != null) {
            etReponseSuite.getText().clear();
        }
    }

    private void verifierSuite() {
        if (partieTerminee) {
            Toast.makeText(this, R.string.partie_terminee, Toast.LENGTH_SHORT).show();
            return;
        }
        String saisie = etReponseSuite.getText().toString().trim();
        if (saisie.isEmpty()) {
            Toast.makeText(this, R.string.saisie_obligatoire, Toast.LENGTH_SHORT).show();
            return;
        }

        int reponse;
        try {
            reponse = Integer.parseInt(saisie);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.saisie_obligatoire, Toast.LENGTH_SHORT).show();
            return;
        }

        int attendue = REPONSES_SUITES[ordreSuites[suiteCourante]];
        if (reponse == attendue) {
            bonnesReponses++;
            Toast.makeText(this, R.string.suite_correcte, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.suite_incorrecte, attendue),
                    Toast.LENGTH_SHORT).show();
        }
        etReponseSuite.getText().clear();
        suiteCourante++;

        if (suiteCourante == NB_SUITES_PAR_PARTIE) {
            // 2 points par bonne réponse (max 10), victoire à partir de 3 bonnes réponses
            String res = (bonnesReponses >= 3) ? "Victoire" : "Défaite";
            terminerPartie(getString(R.string.suite_finie, bonnesReponses, NB_SUITES_PAR_PARTIE),
                    res, bonnesReponses * 2,
                    getString(R.string.suite_details, bonnesReponses, NB_SUITES_PAR_PARTIE));
        } else {
            rafraichirAffichage();
        }
    }

    // ================= Mémoire de paires =================

    /** Crée les 12 boutons-cartes (4 lignes x 3 colonnes) dans le conteneur. */
    private void creerGrilleMemoire() {
        int marge = (int) (4 * getResources().getDisplayMetrics().density);
        int nbLignes = NB_CARTES / NB_COLONNES;
        for (int l = 0; l < nbLignes; l++) {
            LinearLayout ligne = new LinearLayout(this);
            ligne.setOrientation(LinearLayout.HORIZONTAL);
            ligne.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

            for (int c = 0; c < NB_COLONNES; c++) {
                final int index = l * NB_COLONNES + c;
                MaterialButton carte = new MaterialButton(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(marge, marge, marge, marge);
                carte.setLayoutParams(lp);
                carte.setTextSize(32);
                carte.setPadding(0, 0, 0, 0);
                carte.setInsetTop(0);
                carte.setInsetBottom(0);
                carte.setMinWidth(0);
                carte.setMinimumWidth(0);
                carte.setMinHeight(0);
                carte.setMinimumHeight(0);
                carte.setCornerRadius(marge * 3);
                carte.setOnClickListener(v -> onCarteCliquee(index));
                cartesVues[index] = carte;
                ligne.addView(carte);
            }
            grilleMemoire.addView(ligne);
        }
    }

    /** Mélange les 12 cartes (chaque symbole apparaît 2 fois). */
    private void nouveauMemoire() {
        ArrayList<Integer> paquet = new ArrayList<>();
        for (int i = 0; i < NB_PAIRES; i++) {
            paquet.add(i);
            paquet.add(i);
        }
        Collections.shuffle(paquet, random);
        for (int i = 0; i < NB_CARTES; i++) {
            cartes[i] = paquet.get(i);
            trouvees[i] = false;
        }
        premiereCarte = -1;
        secondeCarte = -1;
        coups = 0;
        pairesTrouvees = 0;
    }

    private void onCarteCliquee(int index) {
        if (partieTerminee) {
            Toast.makeText(this, R.string.partie_terminee, Toast.LENGTH_SHORT).show();
            return;
        }
        // Ignore : 2 cartes déjà retournées, carte déjà trouvée, ou même carte recliquée
        if (secondeCarte != -1 || trouvees[index] || index == premiereCarte) {
            return;
        }

        if (premiereCarte == -1) {
            premiereCarte = index;
            rafraichirAffichage();
            return;
        }

        secondeCarte = index;
        coups++;

        if (cartes[premiereCarte] == cartes[secondeCarte]) {
            // Paire trouvée : les cartes restent visibles
            trouvees[premiereCarte] = true;
            trouvees[secondeCarte] = true;
            pairesTrouvees++;
            premiereCarte = -1;
            secondeCarte = -1;

            if (pairesTrouvees == NB_PAIRES) {
                int sc;
                if (coups <= 9) {
                    sc = 10;
                } else if (coups <= 13) {
                    sc = 7;
                } else {
                    sc = 4;
                }
                terminerPartie(getString(R.string.memoire_finie), "Victoire", sc,
                        getString(R.string.memoire_details, coups));
            } else {
                rafraichirAffichage();
            }
        } else {
            // Pas une paire : on laisse voir les 2 cartes puis on les recache
            rafraichirAffichage();
            handler.postDelayed(() -> {
                premiereCarte = -1;
                secondeCarte = -1;
                rafraichirAffichage();
            }, DELAI_RETOURNEMENT);
        }
    }

    // ================= Affichage =================

    private void rafraichirAffichage() {
        panelSuite.setVisibility(modeMemoire ? View.GONE : View.VISIBLE);
        grilleMemoire.setVisibility(modeMemoire ? View.VISIBLE : View.GONE);

        if (modeMemoire) {
            afficherCartes();
            if (!partieTerminee) {
                tvStatut.setText(getString(R.string.statut_memoire,
                        coups, pairesTrouvees, NB_PAIRES));
            }
        } else {
            int affichee = Math.min(suiteCourante, NB_SUITES_PAR_PARTIE - 1);
            tvSuite.setText(SUITES[ordreSuites[affichee]]);
            if (!partieTerminee) {
                tvStatut.setText(getString(R.string.statut_suite,
                        suiteCourante + 1, NB_SUITES_PAR_PARTIE, bonnesReponses));
            }
        }
    }

    private void afficherCartes() {
        int couleurCachee = getResources().getColor(R.color.carte_cachee, getTheme());
        int couleurVisible = getResources().getColor(R.color.case_fond, getTheme());
        int couleurTrouvee = getResources().getColor(R.color.carte_trouvee, getTheme());
        int couleurTexteCache = getResources().getColor(R.color.white, getTheme());
        int couleurTexteVisible = getResources().getColor(R.color.black, getTheme());

        for (int i = 0; i < NB_CARTES; i++) {
            Button carte = cartesVues[i];
            boolean visible = trouvees[i] || i == premiereCarte || i == secondeCarte;
            if (visible) {
                carte.setText(SYMBOLES[cartes[i]]);
                carte.setTextColor(couleurTexteVisible);
                carte.setBackgroundTintList(ColorStateList.valueOf(
                        trouvees[i] ? couleurTrouvee : couleurVisible));
            } else {
                carte.setText(R.string.carte_cachee);
                carte.setTextColor(couleurTexteCache);
                carte.setBackgroundTintList(ColorStateList.valueOf(couleurCachee));
            }
        }
    }

    // ================= Cycle de vie / état =================

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("modeMemoire", modeMemoire);
        outState.putBoolean("terminee", partieTerminee);
        outState.putString("resultat", resultat);
        outState.putInt("score", score);
        outState.putString("details", details);
        outState.putIntArray("ordreSuites", ordreSuites);
        outState.putInt("suiteCourante", suiteCourante);
        outState.putInt("bonnesReponses", bonnesReponses);
        outState.putIntArray("cartes", cartes);
        outState.putBooleanArray("trouvees", trouvees);
        // Si 2 cartes non appariées sont en attente de retournement, on les recache
        outState.putInt("premiereCarte", secondeCarte == -1 ? premiereCarte : -1);
        outState.putInt("coups", coups);
        outState.putInt("paires", pairesTrouvees);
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
        handler.removeCallbacksAndMessages(null);
    }
}
