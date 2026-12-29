package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuLocalFinished7Controller implements EventHandler<javafx.event.ActionEvent> {
    private final java.lang.Runnable fin;
    private final fr.cordonnier.tcg.models.jeu.JeuLocal owner;

    public JeuLocalFinished7Controller(java.lang.Runnable fin, fr.cordonnier.tcg.models.jeu.JeuLocal owner) {
        this.fin = fin;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent end) {
                owner.gameState = 2;
                fin.run();
    }
}
