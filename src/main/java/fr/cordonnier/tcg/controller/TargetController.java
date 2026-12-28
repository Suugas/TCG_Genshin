package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;
import fr.cordonnier.tcg.modelsBis.GameState;
import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.modelsBis.game_events.*;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.views.*;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import java.util.*;

/** Clic sur un halo posé sur un personnage ou une invocation. */
public class TargetController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CardInfo card;
    private final int target;

    public TargetController(GameController game, CardInfo card, int target) {
        this.game = game;
        this.card = card;
        this.target = target;
    }

    @Override
    public void handle(MouseEvent event) {
        event.consume();
        CardViewController.play(game, card, target);
    }
}
