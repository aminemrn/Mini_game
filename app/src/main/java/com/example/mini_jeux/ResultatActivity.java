package com.example.mini_jeux;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ResultatActivity extends AppCompatActivity {

    private String jeu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);

        TextView tvTitre = findViewById(R.id.tvTitreResultat);
        TextView tvJeu = findViewById(R.id.tvJeuResultat);
        TextView tvResultat = findViewById(R.id.tvResultat);
        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvDetails = findViewById(R.id.tvDetailsResultat);
        Button btnRejouer = findViewById(R.id.btnRejouer);
        Button btnMenu = findViewById(R.id.btnMenuResultat);

        Intent intent = getIntent();
        jeu = intent.getStringExtra("jeu");
        String resultat = intent.getStringExtra("resultat");
        int score = intent.getIntExtra("score", 0);
        String details = intent.getStringExtra("details");

        if (jeu == null) jeu = "";
        if (resultat == null) resultat = "";
        if (details == null) details = "";

        tvTitre.setText(R.string.titre_resultat);
        tvJeu.setText(getString(R.string.jeu_resultat, jeu));
        tvResultat.setText(getString(R.string.resultat_partie, resultat));
        tvScore.setText(getString(R.string.score_partie, score));
        tvDetails.setText(details);

        // Enregistrement de la partie, une seule fois (pas à nouveau après une rotation)
        boolean comptePoints = intent.getBooleanExtra("comptePoints", true);
        PartieDAO dao = AppDataBase.getInstance(this).partieDAO();
        String nom = Joueur.lireNom(this);
        if (savedInstanceState == null) {
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
                    .format(new Date());
            dao.ajouterPartie(new Partie(nom, jeu, resultat, comptePoints ? score : 0, date));
        }

        TextView tvTotal = findViewById(R.id.tvTotalResultat);
        String total = getString(R.string.total_joueur, nom, dao.totalPoints(nom));
        if (!comptePoints) {
            tvScore.setVisibility(View.GONE);
            total = getString(R.string.points_non_comptes) + "\n" + total;
        }
        tvTotal.setText(total);

        btnRejouer.setOnClickListener(v -> rejouer());
        btnMenu.setOnClickListener(v -> {
            Intent menuIntent = new Intent(this, MainActivity.class);
            menuIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(menuIntent);
            finish();
        });
    }

    private void rejouer() {
        Intent intent;
        if ("Morpion".equals(jeu)) {
            intent = new Intent(this, MorpionActivity.class);
        } else if ("Devinettes".equals(jeu)) {
            intent = new Intent(this, DevinettesActivity.class);
        } else if ("Logique".equals(jeu)) {
            intent = new Intent(this, LogiqueActivity.class);
        } else {
            intent = new Intent(this, MainActivity.class);
        }
        intent.putExtra("jeu", jeu);
        // Pour les jeux de logique : relancer le même sous-jeu (suite / mémoire)
        intent.putExtra("mode", getIntent().getStringExtra("mode"));
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}