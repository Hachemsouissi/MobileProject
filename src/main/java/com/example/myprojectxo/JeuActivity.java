package com.example.myprojectxo;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class JeuActivity extends AppCompatActivity {
    private Jeu jeu;
    private Button[][] buttons = new Button[3][3];
    private TextView gameNumberText, turnIndicator, currentPlayerSymbol;
    private TextView scoreXText, scoreOText, drawText;

    private int partiesTotales;
    private int partieActuelle = 1;
    private int scoreX = 0;
    private int scoreO = 0;
    private int nuls = 0;
    private boolean tournoiTermine = false;
    private String symboleJoueur;

    private static final String TAG = "JeuActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.jeu_activity);
            Log.d(TAG, "Layout inflated successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error inflating layout: " + e.getMessage());
            Toast.makeText(this, "Error loading game screen", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Intent intent = getIntent();
        partiesTotales = intent.getIntExtra("PARTIES_TOTALES", 5);
        symboleJoueur = intent.getStringExtra("SYMBOLE_JOUEUR");

        Log.d(TAG, "Parties totales: " + partiesTotales + ", Symbole joueur: " + symboleJoueur);

        initViews();
        initGame();
        updateUI();
        setupBackPressedCallback();
    }

    private void setupBackPressedCallback() {
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!tournoiTermine) {
                    showQuitConfirmationDialog();
                } else {
                    setEnabled(false);
                    JeuActivity.super.onBackPressed();
                }
            }
        };

        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    private void initViews() {
        try {
            gameNumberText = findViewById(R.id.gameNumberText);
            turnIndicator = findViewById(R.id.turnIndicator);
            currentPlayerSymbol = findViewById(R.id.currentPlayerSymbol);
            scoreXText = findViewById(R.id.scoreXText);
            scoreOText = findViewById(R.id.scoreOText);
            drawText = findViewById(R.id.drawText);
            buttons[0][0] = findViewById(R.id.btn00);
            buttons[0][1] = findViewById(R.id.btn01);
            buttons[0][2] = findViewById(R.id.btn02);
            buttons[1][0] = findViewById(R.id.btn10);
            buttons[1][1] = findViewById(R.id.btn11);
            buttons[1][2] = findViewById(R.id.btn12);
            buttons[2][0] = findViewById(R.id.btn20);
            buttons[2][1] = findViewById(R.id.btn21);
            buttons[2][2] = findViewById(R.id.btn22);
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (buttons[i][j] == null) {
                        Log.e(TAG, "Button at position [" + i + "][" + j + "] is null!");
                    }
                }
            }
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    final int finalI = i;
                    final int finalJ = j;
                    if (buttons[i][j] != null) {
                        buttons[i][j].setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (!tournoiTermine) {
                                    jouerCoup(finalI, finalJ);
                                }
                            }
                        });
                    }
                }
            }
            CardView btnReset = findViewById(R.id.btnResetGame);
            CardView btnBack = findViewById(R.id.btnBack);

            if (btnReset != null) {
                btnReset.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        resetPartieActuelle();
                    }
                });
            } else {
                Log.e(TAG, "btnResetGame is null!");
            }

            if (btnBack != null) {
                btnBack.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showQuitConfirmationDialog();
                    }
                });
            } else {
                Log.e(TAG, "btnBack is null!");
            }

            Log.d(TAG, "All views initialized successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            Toast.makeText(this, "Error initializing game", Toast.LENGTH_LONG).show();
        }
    }

    private void initGame() {
        jeu = new Jeu();
        updatePlayerTurnUI();
    }

    private void jouerCoup(int ligne, int col) {
        if (jeu.jouerCoup(ligne, col)) {
            buttons[ligne][col].setText(jeu.getSymboleCase(ligne, col));
            buttons[ligne][col].setEnabled(false);
            if (jeu.verifierVictoire()) {
                handleVictoire();
            }
            else if (jeu.verifierPartieNulle()) {
                handleMatchNul();
            }
            else {
                jeu.changerJoueur();
                updatePlayerTurnUI();
            }
        }
    }

    private void handleVictoire() {
        String gagnant = jeu.getJoueurActuel();
        if (gagnant.equals("X")) {
            scoreX++;
        } else {
            scoreO++;
        }
        disableAllButtons();
        updateScores();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(JeuActivity.this,
                        "🎉 Le joueur " + gagnant + " a gagné !",
                        Toast.LENGTH_LONG).show();

                passerPartieSuivante();
            }
        }, 1500);
    }

    private void handleMatchNul() {
        nuls++;
        disableAllButtons();
        updateScores();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(JeuActivity.this,
                        "🤝 Match nul !",
                        Toast.LENGTH_LONG).show();

                passerPartieSuivante();
            }
        }, 1500);
    }

    private void passerPartieSuivante() {
        partieActuelle++;

        if (partieActuelle > partiesTotales) {
            finTournoi();
        } else {
            resetPartieActuelle();
        }
    }

    private void resetPartieActuelle() {
        jeu = new Jeu();
        resetGrille();
        updateUI();
    }

    private void resetGrille() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j] != null) {
                    buttons[i][j].setText("");
                    buttons[i][j].setEnabled(true);
                }
            }
        }
    }

    private void updateUI() {
        updateGameNumber();
        updatePlayerTurnUI();
        updateScores();
    }

    private void updateGameNumber() {
        if (gameNumberText != null) {
            gameNumberText.setText("🎯 Partie " + partieActuelle + " / " + partiesTotales);
        }
    }

    private void updatePlayerTurnUI() {
        String joueur = jeu.getJoueurActuel();
        if (currentPlayerSymbol != null) {
            currentPlayerSymbol.setText(joueur);
        }

        if (turnIndicator != null) {
            if (joueur.equals(symboleJoueur)) {
                turnIndicator.setText("🔴 À ton tour de jouer !");
            } else {
                turnIndicator.setText("⏳ Tour de l'adversaire...");
            }
        }
    }

    private void updateScores() {
        if (scoreXText != null) scoreXText.setText(String.valueOf(scoreX));
        if (scoreOText != null) scoreOText.setText(String.valueOf(scoreO));
        if (drawText != null) drawText.setText(String.valueOf(nuls));
    }

    private void disableAllButtons() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j] != null) {
                    buttons[i][j].setEnabled(false);
                }
            }
        }
    }

    private void finTournoi() {
        tournoiTermine = true;
        String vainqueur;
        if (scoreX > scoreO) {
            vainqueur = "X";
        } else if (scoreO > scoreX) {
            vainqueur = "O";
        } else {
            vainqueur = "Égalité";
        }
        TournoiResultat resultat = new TournoiResultat(scoreX, scoreO, nuls, partiesTotales, vainqueur);

        showResultDialog(resultat);
    }

    private void showResultDialog(final TournoiResultat resultat) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🏆 Tournoi Terminé !");

        String message = "Résultat final du tournoi :\n\n" +
                "Joueur ❌ : " + scoreX + " victoires\n" +
                "Joueur ⭕ : " + scoreO + " victoires\n" +
                "⚖️ Matchs nuls : " + nuls + "\n" +
                "📊 Total parties : " + partiesTotales + "\n\n";

        if (resultat.getVainqueur().equals("Égalité")) {
            message += "🎊 Résultat : " + resultat.getVainqueur() + " !";
        } else {
            message += "🏅 Vainqueur : Joueur " + resultat.getVainqueur() + " !";
        }

        builder.setMessage(message);

        builder.setPositiveButton("💾 Sauvegarder", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                sauvegarderResultat(resultat);
                retourAccueil();
            }
        });

        builder.setNegativeButton("🏠 Accueil", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                retourAccueil();
            }
        });

        builder.setCancelable(false);
        builder.show();
    }

    private void sauvegarderResultat(TournoiResultat resultat) {
        try {
            FileOutputStream fos = openFileOutput("tournoi_resultat.dat", MODE_PRIVATE);
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(resultat);
            oos.close();
            fos.close();

            Toast.makeText(this, "Résultats sauvegardés !", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, " Erreur lors de la sauvegarde", Toast.LENGTH_SHORT).show();
        }
    }

    private void retourAccueil() {
        Intent intent = new Intent(JeuActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void showQuitConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Quitter le tournoi");
        builder.setMessage("Voulez-vous vraiment quitter le tournoi ? Les scores actuels seront perdus.");

        builder.setPositiveButton("Oui", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                retourAccueil();
            }
        });

        builder.setNegativeButton("Non", null);
        builder.show();
    }
}