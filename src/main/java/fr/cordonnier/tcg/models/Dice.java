package fr.cordonnier.tcg.models;

import fr.cordonnier.tcg.utils.Dice3D;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.image.ImageView;
import javafx.scene.shape.MeshView;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

public class Dice {
    private Element face;
    public boolean isClicked = false;
    private MeshView vue3D;
    private Rotate rx, ry, rz;
    private boolean estJoueur1; // ✅ nécessaire pour le mapping

    public Dice(){}

    public Dice(Element ele){
        this.face = ele;
    }

    public static Element lancer(){
        Element[] elements = Element.values();
        int i = (int)(Math.random()*8);
        return elements[i];
    }

    public void changerFace(Element ele){
        this.face = ele;
    }

    public ImageView affichageDice(){
        return getFace().getViualDice();
    }

    public ImageView affichageCost(){
        return getFace().getVisualCost();
    }

    public void preparerVue3D(boolean estJoueur1) {
        this.estJoueur1 = estJoueur1; // ✅ on mémorise
        this.vue3D = Dice3D.createOctahedron(40f);
        this.rx = new Rotate(0, Rotate.X_AXIS);
        this.ry = new Rotate(0, Rotate.Y_AXIS);
        this.rz = new Rotate(0, Rotate.Z_AXIS);
        this.vue3D.getTransforms().addAll(rx, ry, rz);
        if (estJoueur1) this.rz.setAngle(180);
    }

    // ✅ Mapping corrigé — différent selon joueur 1 (rz=180) ou joueur 2 (rz=0)
    private double[] calculerAnglesCibles() {
        double tours = 1080;
        double cibleX = tours;
        double cibleY = tours;

        if (estJoueur1) {
            // Joueur 1 (rz=180) — les faces haut/bas sont inversées
            switch (this.face) {
                case OMNI:    cibleX -= 35; cibleY -= 45;  break; // case 0
                case HYDRO:   cibleX -= 35; cibleY -= 135; break; // case 1
                case ELECTRO: cibleX -= 35; cibleY += 135; break; // case 2
                case DENDRO:  cibleX -= 35; cibleY += 45;  break; // case 3
                case CRYO:    cibleX += 35; cibleY -= 45;  break; // case 4
                case PYRO:    cibleX += 35; cibleY -= 135; break; // case 5
                case GEO:     cibleX += 35; cibleY += 135; break; // case 6
                case ANEMO:   cibleX += 35; cibleY += 45;  break; // case 7
                default: break;
            }
        } else {
            // Joueur 2 (rz=0) — mapping réel vérifié empiriquement
            switch (this.face) {
                case ANEMO:   cibleX -= 35; cibleY -= 45;  break; // case 0
                case GEO:     cibleX -= 35; cibleY -= 135; break; // case 1
                case PYRO:    cibleX -= 35; cibleY += 135; break; // case 2
                case CRYO:    cibleX -= 35; cibleY += 45;  break; // case 3
                case DENDRO:  cibleX += 35; cibleY -= 45;  break; // case 4
                case ELECTRO: cibleX += 35; cibleY -= 135; break; // case 5
                case HYDRO:   cibleX += 35; cibleY += 135; break; // case 6
                case OMNI:    cibleX += 35; cibleY += 45;  break; // case 7
                default: break;
            }
        }
        return new double[]{cibleX, cibleY};
    }

    public void setRotationToFace() {
        double[] angles = calculerAnglesCibles();
        rx.setAngle(angles[0] % 360);
        ry.setAngle(angles[1] % 360);
    }

    public void lancerDeAnimation(double startX, double startY, double targetX, double targetY, Runnable onFinish) {
        double[] angles = calculerAnglesCibles();

        vue3D.setTranslateX(startX);
        vue3D.setTranslateY(startY);

        TranslateTransition vol = new TranslateTransition(Duration.seconds(1.5), vue3D);
        vol.setToX(targetX);
        vol.setToY(targetY);

        Timeline spin = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(rx.angleProperty(), rx.getAngle()),
                        new KeyValue(ry.angleProperty(), ry.getAngle())
                ),
                new KeyFrame(Duration.seconds(1.5),
                        new KeyValue(rx.angleProperty(), angles[0]),
                        new KeyValue(ry.angleProperty(), angles[1])
                )
        );

        ParallelTransition lancerComplet = new ParallelTransition(vol, spin);
        lancerComplet.setOnFinished(e -> {
            rx.setAngle(angles[0] % 360);
            ry.setAngle(angles[1] % 360);
            if(onFinish != null) onFinish.run();
        });
        lancerComplet.play();
    }

    public void relancerDeAnimation(Runnable onFinish) {
        this.face = lancer();
        double[] angles = calculerAnglesCibles();

        TranslateTransition saut = new TranslateTransition(Duration.seconds(0.8), vue3D);
        saut.setByY(-80);
        saut.setAutoReverse(true);
        saut.setCycleCount(2);

        Timeline spin = new Timeline(
                new KeyFrame(Duration.seconds(0.8),
                        new KeyValue(rx.angleProperty(), angles[0]),
                        new KeyValue(ry.angleProperty(), angles[1])
                )
        );

        ParallelTransition relance = new ParallelTransition(saut, spin);
        relance.setOnFinished(e -> {
            rx.setAngle(angles[0] % 360);
            ry.setAngle(angles[1] % 360);
            if(onFinish != null) onFinish.run();
        });
        relance.play();
    }

    public MeshView getVue3D() { return vue3D; }
    public Element getFace() { return face; }

    @Override
    public String toString() { return face.toString(); }
}