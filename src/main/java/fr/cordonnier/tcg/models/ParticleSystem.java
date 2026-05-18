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

    public void eteincel(double x, double y, Color couleur, int quantite, int vit, int taille) {
        for (int i = 0; i < quantite; i++) {
            particules.add(new Particule(x, y, couleur, taille, vit));
        }
    }

    public void shot(double startX, double startY, double endX, double endY, Color color, int duree){

        double deltaX = endX - startX;
        double deltaY = endY - startY;

        double vX = deltaX/duree;
        double vY = deltaY/duree;

        Timeline timeline = new Timeline();

        for (int i = 0; i < duree; i++){
            final int y = i;
            KeyFrame x = new KeyFrame(Duration.millis(i*duree), actionEvent -> {
                eteincel(startX + y*vX, startY + y*vY, color, 50, 2, 3);
            });
            timeline.getKeyFrames().add(x);
        }

        timeline.setOnFinished(actionEvent -> {
            System.out.println("Déclanchement de l'animation");
        });
        timeline.play();
    }

    /**
     * Animation d'implosion continue. Les particules apparaissent progressivement
     * autour de la cible et convergent vers le centre pendant toute la durée.
     *
     * @param cibleX         Coordonnée X du point d'arrivée
     * @param cibleY         Coordonnée Y du point d'arrivée
     * @param color          Couleur des particules
     * @param quantiteTotale Nombre TOTAL de particules à générer sur toute l'animation
     * @param dureeMs        Durée pendant laquelle des particules continuent d'apparaître
     */
    public void implosion(double cibleX, double cibleY, Color color, int quantiteTotale, double dureeMs) {
        Timeline timeline = new Timeline();

        // On génère des particules par petites vagues (ex: toutes les 30 ms) pour que ce soit fluide
        int intervalleMs = 30;
        int nbVagues = (int) (dureeMs / intervalleMs);
        if (nbVagues <= 0) nbVagues = 1;

        int particulesParVague = Math.max(1, quantiteTotale / nbVagues);

        // On définit le temps qu'une particule met à faire le trajet jusqu'au centre (ex: 400 ms)
        double tempsDeVolMs = 400.0;
        double framesTheoriques = tempsDeVolMs / (1000.0 / 60.0); // Nb de frames à 60 FPS
        double decayRequis = 1.0 / framesTheoriques; // Pour qu'elle meure pile en arrivant au centre

        for (int i = 0; i < nbVagues; i++) {
            KeyFrame frame = new KeyFrame(Duration.millis(i * intervalleMs), actionEvent -> {

                // À chaque vague, on génère un petit groupe de particules
                for (int j = 0; j < particulesParVague; j++) {
                    double angle = Math.random() * Math.PI * 2;
                    double distance = 80 + Math.random() * 120; // Apparaissent entre 80px et 200px

                    double startX = cibleX + Math.cos(angle) * distance;
                    double startY = cibleY + Math.sin(angle) * distance;

                    Particule p = new Particule(startX, startY, color, 3, 0);

                    // On dirige la particule tout droit vers le centre
                    p.vx = (cibleX - startX) / framesTheoriques;
                    p.vy = (cibleY - startY) / framesTheoriques;

                    // On écrase le 'decay' pour que la particule disparaisse naturellement au bout de son voyage
                    p.decay = decayRequis;

                    particules.add(p);
                }
            });
            timeline.getKeyFrames().add(frame);
        }

        // On lance la génération continue
        timeline.play();
    }
}