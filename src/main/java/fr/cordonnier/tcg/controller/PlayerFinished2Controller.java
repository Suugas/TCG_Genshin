package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import java.util.*;
import fr.cordonnier.tcg.models.cards.*;
import javafx.animation.*;
import javafx.scene.image.ImageView;
import fr.cordonnier.tcg.models.*;
import javafx.event.EventHandler;

public class PlayerFinished2Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final javafx.scene.image.ImageView fausseCarte;
    private final int index;
    private final int cartesAPiocher;
    private final java.lang.Runnable finAction;
    private final fr.cordonnier.tcg.models.Player owner;

    public PlayerFinished2Controller(fr.cordonnier.tcg.modelsBis.GameEngine engine, javafx.scene.image.ImageView fausseCarte, int index, int cartesAPiocher, java.lang.Runnable finAction, fr.cordonnier.tcg.models.Player owner) {
        this.engine = engine;
        this.fausseCarte = fausseCarte;
        this.index = index;
        this.cartesAPiocher = cartesAPiocher;
        this.finAction = finAction;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            engine.board().grid.getChildren().remove(fausseCarte);
            if (index == cartesAPiocher - 1) {
                engine.board().updateMainP(engine, owner);
            }
            finAction.run();
    }
}
