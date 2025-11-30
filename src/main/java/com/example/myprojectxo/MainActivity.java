package com.example.myprojectxo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class MainActivity extends AppCompatActivity {

    public static final String FICHIER_SAUVEGARDE = "tournoi_resultat.dat";

    private Spinner spinnerParties;
    private RadioButton rbX;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerParties = findViewById(R.id.spinner_parties);
        rbX = findViewById(R.id.radio_x);
        CardView btnJouer = findViewById(R.id.btn_jouer);
        CardView btnPrincipes = findViewById(R.id.btn_principes);
        CardView btnScores = findViewById(R.id.btn_scores);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.nombre_parties_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerParties.setAdapter(adapter);

        btnJouer.setOnClickListener(v -> demarrerTournoi());
        btnScores.setOnClickListener(v -> recupererEtAfficherScores());
        btnPrincipes.setOnClickListener(v -> afficherPrincipes());
    }

    private void demarrerTournoi() {
        try {
            String selection = spinnerParties.getSelectedItem().toString().split(" ")[0];
            int maxParties = Integer.parseInt(selection);
            String symboleJoueur = rbX.isChecked() ? "X" : "O";

            Intent intent = new Intent(this, JeuActivity.class);
            intent.putExtra("PARTIES_TOTALES", maxParties);
            intent.putExtra("SYMBOLE_JOUEUR", symboleJoueur);
            startActivity(intent);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors du démarrage du tournoi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void afficherPrincipes() {
        new AlertDialog.Builder(this)
                .setTitle("🎮 Principe du Jeu X-O")
                .setMessage("Alignez trois symboles (X ou O) sur une ligne, colonne ou diagonale pour gagner une partie. Le tournoi cumule les victoires sur le nombre de parties choisies.")
                .setPositiveButton("Compris", null)
                .show();
    }

    private void recupererEtAfficherScores() {
        try {
            File fichier = new File(getFilesDir(), FICHIER_SAUVEGARDE);
            if (!fichier.exists()) {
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
                Toast.makeText(this, "Erreur lors de la lecture des scores sauvegardés.", Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}