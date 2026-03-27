package fr.cordonnier.tcg.models;

import javafx.scene.paint.Color;

public class Particule {
    public double x, y;          // Position actuelle
    public double vx, vy;        // Vitesse (direction et force)
    public double life = 1.0;    // Durée de vie (1.0 = 100%, 0 = morte)
    public double decay;         // Vitesse à laquelle elle meurt
    public Color color;          // Couleur (ou tu pourras mettre une Image plus tard)
    public double size;          // Taille du point dessiné

    public Particule(double x, double y, Color color, double taille, int vit) {
        this.x = x;
        this.y = y;
        this.color = color;

        // Explosion aléatoire : vitesse entre -5 et +5 en X et Y
        this.vx = (Math.random() - 0.5) * vit;
        this.vy = (Math.random() - 0.5) * vit;

        // Elle perd entre 1.5% et 3.5% de vie par frame (à 60 FPS, elle vit environ 1 seconde)
        this.decay = 0.015 + Math.random() * 0.02;

        // Taille aléatoire entre 4 et 8 pixels
        this.size = taille + Math.random() * taille;
    }

    // Met à jour la position mathématique
    // Renvoie 'true' si la particule est morte (life <= 0)
    public boolean update() {
        x += vx;
        y += vy;
        life -= decay;

        // Optionnel : un peu de gravité pour qu'elle retombe
        //vy += 0.2;

        return life <= 0;
    }
}