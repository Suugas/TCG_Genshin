package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopFinished4Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.layout.VBox uiBox;

    public JeuCoopFinished4Controller(javafx.scene.layout.VBox uiBox) {
        this.uiBox = uiBox;
    }

    @Override
    public void handle(javafx.event.ActionEvent done) {
                            FadeTransition showUI = new FadeTransition(Duration.millis(500), uiBox);
                            showUI.setToValue(1.0); showUI.play();
    }
}
