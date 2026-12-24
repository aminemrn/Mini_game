package com.example.mini_jeux;

import android.database.Cursor;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

/** DAO : toutes les opérations sur la table "partie". */
@Dao
public interface PartieDAO {

    @Insert
    long ajouterPartie(Partie p);

    // SimpleCursorAdapter exige une colonne _id
    @Query("SELECT id AS _id, "
            + "jeu || ' - ' || resultat || ' (+' || points || ' pts)' AS titre, "
            + "joueur || ' - ' || date AS sousTitre "
            + "FROM partie ORDER BY id DESC")
    Cursor afficherParties();

    @Query("SELECT * FROM partie WHERE id = :id")
    Partie getPartie(int id);

    @Query("SELECT COALESCE(SUM(points), 0) FROM partie WHERE joueur = :joueur")
    int totalPoints(String joueur);

    @Update
    int modifierPartie(Partie p);

    @Delete
    int supprimerPartie(Partie p);

    @Query("DELETE FROM partie")
    int toutSupprimer();
}
