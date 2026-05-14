package fr.cordonnier.tcg.models;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class ParticleSystem {
    private List<Particule> particules = new ArrayList<>();
    private Canvas canvas;
    private GraphicsContext gc;

    public ParticleSystem(Pane calqueParent, double largeur, double hauteur) {
        // 1. Création de la toile de peinture (Canvas)
        this.canvas = new Canvas();
        this.canvas.widthProperty().bind(calqueParent.widthProperty());
        this.canvas.heightProperty().bind(calqueParent.heightProperty());

        this.gc = canvas.getGraphicsContext2D();

        // 2. On ajoute la toile au calque transparent de ton jeu
        calqueParent.getChildren().add(canvas);

        // 3. La boucle d'animation (60 images par seconde)
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // A. On efface TOUT le dessin précédent
                gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

                // B. On met à jour et on dessine chaque particule vivante
                particules.removeIf(p -> {
                    boolean morte = p.update(); // Fait bouger la particule

                    if (!morte) {
                        // On règle la transparence du feutre selon la vie de la particule
                        gc.setGlobalAlpha(p.life);
                        // On choisit la couleur
                        gc.setFill(p.color);
                        // On dessine le point !
                        gc.fillOval(p.x, p.y, p.size, p.size);
                    }
                    return morte; // Si morte, removeIf la supprime de la liste !
                });

                // On remet l'opacité normale pour ne pas bugger le reste
                gc.setGlobalAlpha(1.0);
            }
        };
        timer.start(); // Lance l'horloge
    }

    public double[] getPos(Node source){
        Bounds positionGlobale = source.localToScene(source.getBoundsInLocal());

        double x = positionGlobale.getMinX();
        double y = positionGlobale.getMinY();

        double centreX = positionGlobale.getMinX() + (positionGlobale.getWidth() / 2);
        double centreY = positionGlobale.getMinY() + (positionGlobale.getHeight() / 2);
        double[] res = {centreX, centreY};

        return res;
    }

    /// /////////////////////////////////////////////
    ///                 EFFECT
    /// /////////////////////////////////////////////
    public void explosion(double x, double y, Color couleur, int quantite, int vit) {
        for (int i = 0; i < quantite; i++) {
            particules.add(new Particule(x, y, couleur, 80, vit));
        }
    }

    public void eteincel(double x, double y, Color couleur, int quantite, int vit) {
        for (int i = 0; i < quantite; i++) {
            particules.add(new Particule(x, y, couleur, 3, vit));
        }
    }

    public void shot(double startX, double startY, double endX, double endY, Color color){

        double deltaX = endX - startX;
        double deltaY = endY - startY;

        int duree = 20;

        double vX = deltaX/duree;
        double vY = deltaY/duree;

        Timeline timeline = new Timeline();

        for (int i = 0; i < duree; i++){
            final int y = i;
            KeyFrame x = new KeyFrame(Duration.millis(i*duree), actionEvent -> {
                eteincel(startX + y*vX, startY + y*vY, color, 50, 2);
            });
            timeline.getKeyFrames().add(x);
        }

        timeline.setOnFinished(actionEvent -> {
            System.out.println("Déclanchement de l'animation");
        });
        timeline.play();
    }
}