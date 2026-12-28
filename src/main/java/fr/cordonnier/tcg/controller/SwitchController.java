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
import javafx.scene.layout.Pane;

public class SwitchController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final ChooseCharacter command;

    public SwitchController(GameController game, ChooseCharacter command) {
        this.game = game;
        this.command = command;
    }

    @Override
    public void handle(MouseEvent event) {
        event.consume();
        List<Cost> cost = game.engine.switchCost(game.me);
        if (!Costs.canPay(game.me.dice, cost)) return;
        if (Costs.diceCount(cost) == 0) game.submit(command);
        else new DiceSelectionController(game, cost, new Pane(), this::pay).open();
    }

    private void pay(List<Element> dice) {
        game.engine.pay(game.me, dice);
        game.submit(command);
    }
}
