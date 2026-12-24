package com.example.mini_jeux;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** Base Room de l'application (fichier minijeux.db). */
@Database(entities = {Partie.class}, version = 1, exportSchema = false)
public abstract class AppDataBase extends RoomDatabase {

    private static AppDataBase instance;

    public abstract PartieDAO partieDAO();

    /** Une seule instance partagée par toutes les Activity. */
    public static synchronized AppDataBase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDataBase.class, "minijeux.db")
                    .allowMainThreadQueries() // comme dans le cours : base très petite
                    .build();
        }
        return instance;
    }
}
