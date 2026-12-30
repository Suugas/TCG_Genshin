package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.character.characters.*;
import javafx.animation.*;
import javafx.scene.layout.*;
import java.util.*;
import fr.cordonnier.tcg.models.character.*;
import javafx.event.EventHandler;

public class CharacterFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final javafx.scene.layout.Pane root;

    public CharacterFinished2Controller(fr.cordonnier.tcg.modelsBis.GameEngine engine, javafx.scene.layout.Pane root) {
        this.engine = engine;
        this.root = root;
    }

    @Override
    public void handle(javafx.event.ActionEvent event) {
            engine.window().getChildren().remove(root);
    }
}
