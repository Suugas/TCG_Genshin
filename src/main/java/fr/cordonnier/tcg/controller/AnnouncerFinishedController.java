package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.utils.*;
import javafx.event.EventHandler;

public class AnnouncerFinishedController implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final javafx.scene.layout.StackPane root;

    public AnnouncerFinishedController(fr.cordonnier.tcg.models.jeu.Jeu jeu, javafx.scene.layout.StackPane root) {
        this.jeu = jeu;
        this.root = root;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
                        jeu.gameWindow.getChildren().remove(root);
    }
}
