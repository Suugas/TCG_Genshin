package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.characters.*;
import fr.cordonnier.tcg.models.jeu.Jeu;
import javafx.animation.*;
import javafx.scene.layout.*;
import java.util.*;
import fr.cordonnier.tcg.models.character.*;
import javafx.event.EventHandler;

public class CharacterFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.models.jeu.Jeu jeu;
    private final javafx.scene.layout.Pane root;

    public CharacterFinished2Controller(fr.cordonnier.tcg.models.jeu.Jeu jeu, javafx.scene.layout.Pane root) {
        this.jeu = jeu;
        this.root = root;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
            jeu.gameWindow.getChildren().remove(root);
    }
}
