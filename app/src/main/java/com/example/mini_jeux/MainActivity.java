package com.example.mini_jeux;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * F1 - Menu principal : choix du jeu, règles, quitter.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // lie le layout XML à l'Activity
        Log.d(TAG, "onCreate");

        // Récupération des vues avec R.id + findViewById()
        Button btnMorpion = findViewById(R.id.btnMorpion);
        Button btnDevinettes = findViewById(R.id.btnDevinettes);
        Button btnLogique = findViewById(R.id.btnLogique);
        Button btnRegles = findViewById(R.id.btnRegles);
        Button btnQuitter = findViewById(R.id.btnQuitter);

        // Intent explicite vers MorpionActivity (aucune donnée à transmettre)
        btnMorpion.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MorpionActivity.class);
            startActivity(intent);
        });

        // Intent explicite vers DevinettesActivity (classe écrite par un coéquipier)
        btnDevinettes.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DevinettesActivity.class);
            startActivity(intent);
        });

        // Intent explicite vers LogiqueActivity (classe écrite par un coéquipier)
        btnLogique.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LogiqueActivity.class);
            startActivity(intent);
        });

        // Nom du joueur : enregistré dès qu'il change
        EditText etNom = findViewById(R.id.etNomJoueur);
        etNom.setText(Joueur.lireNom(this));
        etNom.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                Joueur.enregistrerNom(MainActivity.this, s.toString());
                afficherTotal();
            }
        });

        findViewById(R.id.btnScores).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ScoresActivity.class)));

        // Règles : boîte de dialogue AlertDialog
        btnRegles.setOnClickListener(v -> afficherRegles());

        // Quitter : ferme l'Activity (donc l'application, car c'est l'Activity racine)
        btnQuitter.setOnClickListener(v -> finish());
    }

    /** Affiche les règles des mini-jeux dans un AlertDialog. */
    private void afficherRegles() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_regles)
                .setMessage(R.string.texte_regles)
                .setPositiveButton(R.string.btn_ok, null)
                .show();
    }

    private void afficherTotal() {
        String nom = Joueur.lireNom(this);
        int total = AppDataBase.getInstance(this).partieDAO().totalPoints(nom);
        TextView tvTotal = findViewById(R.id.tvTotalMenu);
        tvTotal.setText(getString(R.string.total_joueur, nom, total));
    }

    // ----- Cycle de vie (logs pour suivre les appels) -----
    @Override protected void onStart()   { super.onStart();   Log.d(TAG, "onStart"); }
    @Override protected void onResume()  { super.onResume();  afficherTotal(); Log.d(TAG, "onResume"); }
    @Override protected void onPause()   { super.onPause();   Log.d(TAG, "onPause"); }
    @Override protected void onStop()    { super.onStop();    Log.d(TAG, "onStop"); }
    @Override protected void onRestart() { super.onRestart(); Log.d(TAG, "onRestart"); }
    @Override protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy"); }
}