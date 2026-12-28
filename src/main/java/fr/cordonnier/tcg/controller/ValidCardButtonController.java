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

public class ValidCardButtonController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CardInfo card;

    public ValidCardButtonController(GameController game, CardInfo card) {
        this.game = game;
        this.card = card;
    }

    @Override
    public void handle(MouseEvent event) {
        event.consume();
        if (card.target == CardInfo.Target.NONE) CardViewController.play(game, card, -1);
    }
}
