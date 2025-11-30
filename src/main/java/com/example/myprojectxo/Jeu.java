package com.example.myprojectxo;

public class Jeu {
    private final String[][] grille = new String[3][3];
    private String joueurActuel = "X";
    private int coupsJoues = 0;
    public Jeu() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                grille[i][j] = "";
            }
        }
    }
    public boolean jouerCoup(int ligne, int col) {
        if (grille[ligne][col].isEmpty()) {
            grille[ligne][col] = joueurActuel;
            coupsJoues++;
            return true;
        }
        return false;
    }

    public boolean verifierVictoire() {
        String s = joueurActuel;
        for (int i = 0; i < 3; i++) {
            if (grille[i][0].equals(s) && grille[i][1].equals(s) && grille[i][2].equals(s)) {
                return true;
            }
        }
        for (int j = 0; j < 3; j++) {
            if (grille[0][j].equals(s) && grille[1][j].equals(s) && grille[2][j].equals(s)) {
                return true;
            }
        }
        if (grille[0][0].equals(s) && grille[1][1].equals(s) && grille[2][2].equals(s)) {
            return true;
        }
        if (grille[0][2].equals(s) && grille[1][1].equals(s) && grille[2][0].equals(s)) {
            return true;
        }


        return false;
    }
    public boolean verifierPartieNulle() {
        return coupsJoues == 9 && !verifierVictoire();
    }
    public void changerJoueur() {
        joueurActuel = joueurActuel.equals("X") ? "O" : "X";
    }
    public String getJoueurActuel() {
        return joueurActuel;
    }
    public String getSymboleCase(int ligne, int col) {
        return grille[ligne][col];
    }
}