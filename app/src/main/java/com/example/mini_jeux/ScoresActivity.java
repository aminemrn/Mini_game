package com.example.mini_jeux;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/** Historique des parties : consulter, modifier et supprimer. */
public class ScoresActivity extends AppCompatActivity {

    private PartieDAO dao;
    private SimpleCursorAdapter adapter;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        dao = AppDataBase.getInstance(this).partieDAO();
        tvTotal = findViewById(R.id.tvTotalScores);
        ListView liste = findViewById(R.id.listParties);
        liste.setEmptyView(findViewById(R.id.tvVide));

        adapter = new SimpleCursorAdapter(this, android.R.layout.simple_list_item_2, null,
                new String[]{"titre", "sousTitre"},
                new int[]{android.R.id.text1, android.R.id.text2}, 0);
        liste.setAdapter(adapter);

        // id = colonne _id de la ligne touchée
        liste.setOnItemClickListener((parent, view, position, id) -> ouvrirPartie((int) id));
        findViewById(R.id.btnToutEffacer).setOnClickListener(v -> confirmerToutEffacer());
        findViewById(R.id.btnRetourScores).setOnClickListener(v -> finish());

        actualiserListe();
    }

    /** Modifier le nom du joueur d'une partie, ou la supprimer. */
    private void ouvrirPartie(int id) {
        Partie partie = dao.getPartie(id);
        if (partie == null) return;

        EditText champ = new EditText(this);
        champ.setSingleLine();
        champ.setText(partie.joueur);

        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_modifier)
                .setView(champ)
                .setPositiveButton(R.string.btn_modifier, (d, w) -> {
                    String nom = champ.getText().toString().trim();
                    if (nom.isEmpty()) return;
                    partie.joueur = nom;
                    dao.modifierPartie(partie);
                    actualiserListe();
                })
                .setNegativeButton(R.string.btn_supprimer, (d, w) -> confirmerSuppression(partie))
                .setNeutralButton(R.string.btn_annuler, null)
                .show();
    }

    private void confirmerSuppression(Partie partie) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirmer_suppression)
                .setPositiveButton(R.string.btn_supprimer, (d, w) -> {
                    dao.supprimerPartie(partie);
                    actualiserListe();
                })
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
    }

    private void confirmerToutEffacer() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.confirmer_tout_effacer)
                .setPositiveButton(R.string.btn_supprimer, (d, w) -> {
                    dao.toutSupprimer();
                    actualiserListe();
                })
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
    }

    /** Nouveau SELECT puis changeCursor(), qui ferme l'ancien Cursor. */
    private void actualiserListe() {
        Cursor cursor = dao.afficherParties();
        adapter.changeCursor(cursor);
        String nom = Joueur.lireNom(this);
        tvTotal.setText(getString(R.string.total_joueur, nom, dao.totalPoints(nom)));
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        super.onDestroy();
    }
}
