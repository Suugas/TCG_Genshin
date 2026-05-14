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
        this.vue3D = Dice3D.createOctahedron(40f);
        this.rx = new Rotate(0, Rotate.X_AXIS);
        this.ry = new Rotate(0, Rotate.Y_AXIS);
        this.rz = new Rotate(0, Rotate.Z_AXIS);
        this.vue3D.getTransforms().addAll(rx, ry, rz);

        if (estJoueur1) {
            this.rz.setAngle(180);
        }
    }

    // ✅ Switch sur l'Element directement pour éviter les problèmes d'ordinal
    private double[] calculerAnglesCibles() {
        double tours = 1080;
        double cibleX = tours;
        double cibleY = tours;

        switch (this.face) {
            case OMNI:    cibleX -= 35; cibleY -= 45;  break;
            case HYDRO:   cibleX -= 35; cibleY -= 135; break;
            case ELECTRO: cibleX -= 35; cibleY += 135; break;
            case DENDRO:  cibleX -= 35; cibleY += 45;  break;
            case CRYO:    cibleX += 35; cibleY -= 45;  break;
            case PYRO:    cibleX += 35; cibleY -= 135; break;
            case GEO:     cibleX += 35; cibleY += 135; break;
            case ANEMO:   cibleX += 35; cibleY += 45;  break;
            default: break;
        }
        return new double[]{cibleX, cibleY};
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

    //----------------------------------------------
    //             GETTER / SETTER
    //----------------------------------------------

    public MeshView getVue3D() {
        return vue3D;
    }

    public Element getFace(){
        return face;
    }

    //----------------------------------------------
    //                  toString
    //----------------------------------------------

    public String toString(){
        return face.toString();
    }
}