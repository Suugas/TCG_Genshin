package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import javafx.animation.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.utils.*;
import javafx.event.EventHandler;

public class AnnouncerFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final javafx.scene.layout.StackPane root;

    public AnnouncerFinishedController(fr.cordonnier.tcg.modelsBis.GameEngine engine, javafx.scene.layout.StackPane root) {
        this.engine = engine;
        this.root = root;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                        engine.window().getChildren().remove(root);
    }
}
