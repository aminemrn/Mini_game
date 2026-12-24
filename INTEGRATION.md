# Note d'intégration F1 + F2

## Classes (même package, déclarées dans AndroidManifest.xml)
MainActivity (LAUNCHER), MorpionActivity, DevinettesActivity, LogiqueActivity, ResultatActivity

    <activity android:name=".MorpionActivity" android:exported="false" />
    <activity android:name=".DevinettesActivity" android:exported="false" />
    <activity android:name=".LogiqueActivity" android:exported="false" />
    <activity android:name=".ResultatActivity" android:exported="false" />

## Extras envoyés vers ResultatActivity (MorpionActivity)
| Clé        | Type   | Valeur                                   |
|------------|--------|-------------------------------------------|
| "jeu"      | String | "Morpion"                                 |
| "resultat" | String | "Victoire" / "Défaite" / "Match nul"      |
| "score"    | int    | 10 victoire, 5 nul, 0 défaite            |
| "details"  | String | optionnel : "Joueur X", "Ordinateur"...   |

Lecture côté ResultatActivity :
    String jeu = getIntent().getStringExtra("jeu");
    String resultat = getIntent().getStringExtra("resultat");
    int score = getIntent().getIntExtra("score", 0);

(Les devinettes/logique peuvent réutiliser les mêmes clés.)

## Depuis ResultatActivity
- Rejouer : new Intent(this, MorpionActivity.class) + putExtra("jeu", "Morpion"), puis finish().
  (selon "jeu" : DevinettesActivity ou LogiqueActivity)
- Menu : new Intent(this, MainActivity.class) avec
  intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
  puis finish().

## Cycle de vie / état
- MorpionActivity appelle finish() après startActivity(ResultatActivity) : pas de doublon au "Rejouer".
- Rotation : grille, joueur, mode et résultat sont sauvegardés dans onSaveInstanceState().
- onDestroy() annule le Handler (délai de 1,2 s avant ResultatActivity).
- Retour par le bouton Back depuis Morpion : retour au menu (partie perdue, normal).
- style CaseMorpion : dans res/values/styles.xml (ou themes.xml).
