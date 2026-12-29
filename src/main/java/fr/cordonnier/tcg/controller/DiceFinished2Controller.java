package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class DiceFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final double[] angles;
    private final java.lang.Runnable onFinish;
    private final fr.cordonnier.tcg.models.Dice owner;

    public DiceFinished2Controller(double[] angles, java.lang.Runnable onFinish, fr.cordonnier.tcg.models.Dice owner) {
        this.angles = angles;
        this.onFinish = onFinish;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            owner.rx.setAngle(angles[0] % 360);
            owner.ry.setAngle(angles[1] % 360);
            if(onFinish != null) onFinish.run();
    }
}
