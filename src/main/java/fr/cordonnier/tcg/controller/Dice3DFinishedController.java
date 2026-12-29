package fr.cordonnier.tcg.controller;

import javafx.scene.transform.Rotate;
import fr.cordonnier.tcg.utils.*;
import javafx.event.EventHandler;

public class Dice3DFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final int faceGagnante;
    private final javafx.scene.transform.Rotate rx;
    private final double finalCibleX;
    private final javafx.scene.transform.Rotate ry;
    private final double finalCibleY;
    private final javafx.scene.transform.Rotate rz;
    private final double cibleZ;

    public Dice3DFinishedController(int faceGagnante, javafx.scene.transform.Rotate rx, double finalCibleX, javafx.scene.transform.Rotate ry, double finalCibleY, javafx.scene.transform.Rotate rz, double cibleZ) {
        this.faceGagnante = faceGagnante;
        this.rx = rx;
        this.finalCibleX = finalCibleX;
        this.ry = ry;
        this.finalCibleY = finalCibleY;
        this.rz = rz;
        this.cibleZ = cibleZ;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            System.out.println("Le dé a atterri sur la face : " + faceGagnante);
            // Ici tu pourras déclencher la suite de ta "Roll Phase" (ajouter le dé à la réserve, etc.)

            // Optionnel : on remet les angles à leur valeur de base sans les "tours" superflus
            // pour ne pas avoir des nombres infinis si on relance le dé plus tard
            rx.setAngle(finalCibleX % 360);
            ry.setAngle(finalCibleY % 360);
            rz.setAngle(cibleZ % 360);
    }
}
