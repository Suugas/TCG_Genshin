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

public class EndRoundController implements EventHandler<MouseEvent> {
    private final GameController game;

    public EndRoundController(GameController game) { this.game = game; }

    @Override
    public void handle(MouseEvent event) {
        if (!game.canAct() || !game.engine.isTurnOf(game.me)) return;
        game.view.sandglass.showEnded();
        game.submit(new EndRound(game.me.seat, List.copyOf(game.me.dice)));
    }
}
