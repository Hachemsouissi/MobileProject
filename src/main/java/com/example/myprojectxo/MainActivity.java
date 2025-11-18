package com.example.myprojectxo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class MainActivity extends AppCompatActivity {

    // Nom de fichier de sauvegarde. Doit être accessible statiquement par JeuActivity.
    public static final String FICHIER_SAUVEGARDE = "tournoi_xo_data.ser";

    private Spinner spinnerParties;
    private RadioButton rbX;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Lie au layout XML moderne

        // 1. Initialisation des Vues (Widgets)
        spinnerParties = findViewById(R.id.spinner_parties);
        rbX = findViewById(R.id.radio_x);

        Button btnJouer = findViewById(R.id.btn_jouer);
        Button btnPrincipes = findViewById(R.id.btn_principes);
        Button btnScores = findViewById(R.id.btn_scores);

        // Configuration du Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.nombre_parties_array, // Référence le tableau dans strings.xml
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerParties.setAdapter(adapter);

        // 2. Définition des Écouteurs (Listeners)
        btnJouer.setOnClickListener(v -> demarrerTournoi());
        btnScores.setOnClickListener(v -> recupererEtAfficherScores());
        btnPrincipes.setOnClickListener(v -> afficherPrincipes());
    }

    /**
     * Lance l'activité de jeu (JeuActivity) avec les paramètres choisis.
     */
    private void demarrerTournoi() {
        // Récupère la chaîne sélectionnée (ex: "10 parties") et extrait le nombre
        String selection = spinnerParties.getSelectedItem().toString().split(" ")[0];
        try {
            int maxParties = Integer.parseInt(selection);
            String symboleJoueur = rbX.isChecked() ? "X" : "O";

            Intent intent = new Intent(this, JeuActivity.class);
            intent.putExtra("NOMBRE_PARTIES", maxParties);
            intent.putExtra("SYMBOLE_JOUEUR", symboleJoueur);
            startActivity(intent);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez sélectionner le nombre de parties.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Affiche les principes du jeu dans une boîte de dialogue.
     */
    private void afficherPrincipes() {
        new AlertDialog.Builder(this)
                .setTitle("🎮 Principe du Jeu X-O")
                .setMessage("Alignez trois symboles (X ou O) sur une ligne, colonne ou diagonale pour gagner une partie. Le tournoi cumule les victoires sur le nombre de parties choisies.")
                .setPositiveButton("Compris", null)
                .show();
    }

    /**
     * Lit et affiche le dernier TournoiResultat sauvegardé via sérialisation.
     */
    private void recupererEtAfficherScores() {
        File fichier = new File(getFilesDir(), FICHIER_SAUVEGARDE);
        if (!fichier.exists()) {
            // Afficher "Aucun tournoi sauvegardé"
            Toast.makeText(this, "Aucun tournoi sauvegardé.", Toast.LENGTH_LONG).show();
            return;
        }

        try (FileInputStream fis = openFileInput(FICHIER_SAUVEGARDE);
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            TournoiResultat resultat = (TournoiResultat) ois.readObject();

            String message = String.format(
                    "Score Joueur X: %d\nScore Joueur O: %d\nParties Nulles: %d\nTotal Parties: %d\n\n🏆 Vainqueur: %s",
                    resultat.getScoreX(),
                    resultat.getScoreO(),
                    resultat.getPartiesNulles(),
                    resultat.getTotalParties(),
                    resultat.getVainqueur()
            );

            new AlertDialog.Builder(this)
                    .setTitle("Dernier Tournoi Archivé")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();

        } catch (Exception e) {
            // Gérer les erreurs de lecture/désérialisation
            e.printStackTrace();
            Toast.makeText(this, "Erreur lors de la lecture des scores sauvegardés.", Toast.LENGTH_LONG).show();
        }
    }
}