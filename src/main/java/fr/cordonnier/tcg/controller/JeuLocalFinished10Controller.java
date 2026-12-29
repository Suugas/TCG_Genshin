package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuLocalFinished10Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.JeuLocal owner;

    public JeuLocalFinished10Controller(fr.cordonnier.tcg.models.jeu.JeuLocal owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            owner.getApp().showMenu();
    }
}
