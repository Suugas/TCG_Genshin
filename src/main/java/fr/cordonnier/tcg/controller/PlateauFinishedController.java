package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import javafx.event.EventHandler;

public class PlateauFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable actionFin;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final javafx.scene.layout.StackPane pane;

    public PlateauFinishedController(java.lang.Runnable actionFin, fr.cordonnier.tcg.modelsBis.GameEngine engine, javafx.scene.layout.StackPane pane) {
        this.actionFin = actionFin;
        this.engine = engine;
        this.pane = pane;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
            actionFin.run();
            engine.window().getChildren().remove(pane);
    }
}
