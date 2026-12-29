package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.animation.PauseTransition pause;

    public PlateauFinished2Controller(javafx.animation.PauseTransition pause) {
        this.pause = pause;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
            pause.play();
    }
}
