package com.example.myprojectxo;

public class JeuXO {
    private final String[][] grille = new String[3][3];
    private String joueurActuel = "X"; // X commence toujours
    private int coupsJoues = 0;

    /**
     * initialiser la matrice en la remplissant de chaine vide
     **/
    public JeuXO() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                grille[i][j] = "";
            }
        }
    }

    /**
     * methode pour placer le symbole du joueur actuel return true si le coup est valide et joué sinon false
     **/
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
        // 1. Vérification des Lignes (3)
        for (int i = 0; i < 3; i++) {
            if (grille[i][0].equals(s) && grille[i][1].equals(s) && grille[i][2].equals(s)) {
                return true;
            }
        }
        // 2. Vérification des Colonnes (3)
        for (int j = 0; j < 3; j++) {
            if (grille[0][j].equals(s) && grille[1][j].equals(s) && grille[2][j].equals(s)) {
                return true;
            }
        }
        // 3. Vérification Diagonale Principale (0,0 -> 2,2)
        if (grille[0][0].equals(s) && grille[1][1].equals(s) && grille[2][2].equals(s)) {
            return true;
        }
        // 4. Vérification Diagonale Secondaire (0,2 -> 2,0)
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