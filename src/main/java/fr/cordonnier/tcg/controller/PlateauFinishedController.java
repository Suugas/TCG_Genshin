package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.plateau.*;
import javafx.event.EventHandler;

public class PlateauFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable actionFin;
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final javafx.scene.layout.StackPane pane;

    public PlateauFinishedController(java.lang.Runnable actionFin, fr.cordonnier.tcg.models.jeu.Jeu jeu, javafx.scene.layout.StackPane pane) {
        this.actionFin = actionFin;
        this.jeu = jeu;
        this.pane = pane;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
            actionFin.run();
            jeu.gameWindow.getChildren().remove(pane);
    }
}
