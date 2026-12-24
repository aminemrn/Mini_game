package com.example.mini_jeux;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class DevinettesActivity extends AppCompatActivity {

    private static final String TAG = "DevinettesActivity";
    public static final String EXTRA_JEU = "jeu";
    public static final String EXTRA_RESULTAT = "resultat";
    public static final String EXTRA_SCORE = "score";
    public static final String EXTRA_DETAILS = "details";
    public static final String NOM_JEU = "Devinettes";

    private static final int MAX_ESSAIS = 3;

    private static final String[] QUESTIONS = {
            "Je suis plein de trous, mais je peux contenir de l'eau. Qui suis-je ?",
            "Plus je suis sec, plus je deviens mouillé. Qui suis-je ?",
            "Quel animal porte sa maison sur son dos ?",
            "Que se passe-t-il avant une tempête ?",
            "Je suis toujours devant toi, mais tu ne peux jamais me voir. Qui suis-je ?"
    };

    private static final String[][] REPONSES = {
            {"une éponge", "eponge", "l'éponge", "leponge"},
            {"une serviette", "serviette", "la serviette"},
            {"l escargot", "l'escargot", "escargot", "une tortue", "tortue"},
            {"la pluie", "il pleut", "la pluie tombe"},
            {"l'avenir", "avenir", "le futur", "futur"}
    };

    private static final String[] INDICES = {
            "Je suis souvent utilisée pour nettoyer.",
            "On me trouve dans une salle de bain.",
            "Je suis lent et j'ai une coquille.",
            "Je suis un phénomène météorologique.",
            "Le temps me concerne."
    };

    private TextView tvQuestion;
    private TextView tvEssais;
    private TextView tvIndice;
    private EditText etReponse;

    private int questionCourante = 0;
    private int essaisRestants = MAX_ESSAIS;
    private boolean partieTerminee = false;
    private boolean indiceVisible = false;
    private String resultatFinal = "";
    private int scoreFinal = 0;
    private String detailsFinal = "";
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_devinettes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvQuestion = findViewById(R.id.tvQuestion);
        tvEssais = findViewById(R.id.tvEssais);
        tvIndice = findViewById(R.id.tvIndice);
        etReponse = findViewById(R.id.etReponse);
        Button btnValider = findViewById(R.id.btnValider);
        Button btnIndice = findViewById(R.id.btnIndice);
        Button btnNouvelle = findViewById(R.id.btnNouvelleDevinette);
        Button btnMenu = findViewById(R.id.btnMenuDevinettes);

        if (savedInstanceState != null) {
            questionCourante = savedInstanceState.getInt("question", 0);
            essaisRestants = savedInstanceState.getInt("essais", MAX_ESSAIS);
            partieTerminee = savedInstanceState.getBoolean("terminee", false);
            indiceVisible = savedInstanceState.getBoolean("indiceVisible", false);
            resultatFinal = savedInstanceState.getString("resultatFinal", "");
            scoreFinal = savedInstanceState.getInt("scoreFinal", 0);
            detailsFinal = savedInstanceState.getString("detailsFinal", "");
        }

        btnValider.setOnClickListener(v -> verifierReponse());
        btnIndice.setOnClickListener(v -> afficherIndice());
        btnNouvelle.setOnClickListener(v -> nouvelleDevinette());
        btnMenu.setOnClickListener(v -> finish());
        etReponse.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                verifierReponse();
                return true;
            }
            return false;
        });

        rafraichirAffichage();
        if (partieTerminee) {
            programmerEnvoiResultat();
        }
        Log.d(TAG, "onCreate");
    }

    private void verifierReponse() {
        if (partieTerminee) {
            Toast.makeText(this, R.string.partie_terminee_devinette, Toast.LENGTH_SHORT).show();
            return;
        }

        String reponse = etReponse.getText().toString()
                .trim()
                .toLowerCase()
                .replace("’", "'");
        if (reponse.isEmpty()) {
            Toast.makeText(this, R.string.saisie_obligatoire, Toast.LENGTH_SHORT).show();
            return;
        }

        if (estBonneReponse(reponse)) {
            int score;
            if (essaisRestants == MAX_ESSAIS) {
                score = 10;
            } else if (essaisRestants == MAX_ESSAIS - 1) {
                score = 7;
            } else {
                score = 4;
            }
            terminerPartie(getString(R.string.reponse_correcte), "Victoire", score,
                    getString(R.string.bonne_reponse_details, REPONSES[questionCourante][0]));
        } else {
            essaisRestants--;
            if (essaisRestants == 0) {
                terminerPartie(getString(R.string.essais_epuises), "Défaite", 0,
                        getString(R.string.reponse_attendue, REPONSES[questionCourante][0]));
            } else {
                Toast.makeText(this,
                        getString(R.string.reponse_incorrecte, essaisRestants),
                        Toast.LENGTH_SHORT).show();
                rafraichirEssais();
            }
        }
        etReponse.getText().clear();
    }

    private boolean estBonneReponse(String reponse) {
        for (String reponsePossible : REPONSES[questionCourante]) {
            if (reponsePossible.equals(reponse)
                    || reponsePossible.replace(" ", "").equals(reponse.replace(" ", ""))) {
                return true;
            }
        }
        return false;
    }

    private void afficherIndice() {
        indiceVisible = true;
        tvIndice.setText(getString(R.string.indice_prefixe, INDICES[questionCourante]));
        tvIndice.setVisibility(android.view.View.VISIBLE);
    }

    private void nouvelleDevinette() {
        handler.removeCallbacksAndMessages(null);
        questionCourante = (questionCourante + 1) % QUESTIONS.length;
        essaisRestants = MAX_ESSAIS;
        partieTerminee = false;
        indiceVisible = false;
        etReponse.getText().clear();
        rafraichirAffichage();
    }

    private void terminerPartie(String message, String resultat, int score, String details) {
        partieTerminee = true;
        tvEssais.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        resultatFinal = resultat;
        scoreFinal = score;
        detailsFinal = details;
        programmerEnvoiResultat();
    }

    private void programmerEnvoiResultat() {
        handler.postDelayed(() -> {
            Intent intent = new Intent(DevinettesActivity.this, ResultatActivity.class);
            intent.putExtra(EXTRA_JEU, NOM_JEU);
            intent.putExtra(EXTRA_RESULTAT, resultatFinal);
            intent.putExtra(EXTRA_SCORE, scoreFinal);
            intent.putExtra(EXTRA_DETAILS, detailsFinal);
            startActivity(intent);
            finish();
        }, 1200);
    }

    private void rafraichirAffichage() {
        tvQuestion.setText(QUESTIONS[questionCourante]);
        rafraichirEssais();
        if (indiceVisible) {
            tvIndice.setText(getString(R.string.indice_prefixe, INDICES[questionCourante]));
            tvIndice.setVisibility(android.view.View.VISIBLE);
        } else {
            tvIndice.setVisibility(android.view.View.GONE);
        }
    }

    private void rafraichirEssais() {
        tvEssais.setText(getString(R.string.essais_restants, essaisRestants));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("question", questionCourante);
        outState.putInt("essais", essaisRestants);
        outState.putBoolean("terminee", partieTerminee);
        outState.putBoolean("indiceVisible", indiceVisible);
        outState.putString("resultatFinal", resultatFinal);
        outState.putInt("scoreFinal", scoreFinal);
        outState.putString("detailsFinal", detailsFinal);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        Log.d(TAG, "onDestroy");
    }
}