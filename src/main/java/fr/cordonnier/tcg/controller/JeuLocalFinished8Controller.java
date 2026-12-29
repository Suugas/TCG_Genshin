package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuLocalFinished8Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable event;

    public JeuLocalFinished8Controller(java.lang.Runnable event) {
        this.event = event;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                    event.run();
    }
}
