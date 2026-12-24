package com.example.mini_jeux;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Entity : une ligne de la table "partie" = une partie terminée. */
@Entity(tableName = "partie")
public class Partie {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String joueur;
    public String jeu;
    public String resultat;
    public int points;
    public String date;

    public Partie(String joueur, String jeu, String resultat, int points, String date) {
        this.joueur = joueur;
        this.jeu = jeu;
        this.resultat = resultat;
        this.points = points;
        this.date = date;
    }
}
