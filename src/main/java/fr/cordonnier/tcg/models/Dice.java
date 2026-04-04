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
        this.vue3D = Dice3D.createOctahedron(40f); // Taille un peu réduite pour qu'ils rentrent tous
        this.rx = new Rotate(0, Rotate.X_AXIS);
        this.ry = new Rotate(0, Rotate.Y_AXIS);
        this.rz = new Rotate(0, Rotate.Z_AXIS);
        this.vue3D.getTransforms().addAll(rx, ry, rz);

        // Si c'est le joueur 1 (en haut), on tourne le dé de 180° sur Z
        // pour que les icônes soient à l'endroit de son point de vue !
        if (estJoueur1) {
            this.rz.setAngle(180);
        }
    }

    // Méthode pour déterminer l'angle final en fonction de l'élément tiré
    private double[] calculerAnglesCibles() {
        double tours = 1080;
        double cibleX = tours;
        double cibleY = tours;

        // ATTENTION : Modifie ces index selon l'ordre exact de ton enum Element
        // 0=Omni, 1=Hydro, 2=Electro, 3=Dendro, 4=Cryo, 5=Pyro, 6=Geo, 7=Anemo
        int indexFace = this.face.ordinal();

        switch (indexFace) {
            case 0: cibleX -= 35; cibleY -= 45;       break;
            case 1: cibleX -= 35; cibleY -= 135;      break;
            case 2: cibleX -= 35; cibleY += 135;      break;
            case 3: cibleX -= 35; cibleY += 45;       break;
            case 4: cibleX += 35; cibleY -= 45;       break;
            case 5: cibleX += 35; cibleY -= 135;      break;
            case 6: cibleX += 35; cibleY += 135;      break;
            case 7: cibleX += 35; cibleY += 45;       break;
            default: break;
        }
        return new double[]{cibleX, cibleY};
    }

    public void lancerDeAnimation(double startX, double startY, double targetX, double targetY, Runnable onFinish) {
        double[] angles = calculerAnglesCibles();

        vue3D.setTranslateX(startX);
        vue3D.setTranslateY(startY);

        // 1. Déplacement vers le centre avec rebond en Y
        TranslateTransition vol = new TranslateTransition(Duration.seconds(1.5), vue3D);
        vol.setToX(targetX);
        vol.setToY(targetY);

        // 2. Rotation chaotique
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

    // La relance (Rebond sur place)
    public void relancerDeAnimation(Runnable onFinish) {
        this.face = lancer(); // Nouveau tirage !
        double[] angles = calculerAnglesCibles();

        // Petit saut sur place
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
