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

public class TrashCardButtonController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CardInfo card;

    public TrashCardButtonController(GameController game, CardInfo card) {
        this.game = game;
        this.card = card;
    }

    @Override
    public void handle(MouseEvent event) {
        event.consume();
        game.board.reset();
        if (game.me.dice.isEmpty()) return;
        List<Cost> one = List.of(Cost.of(Element.UNALIGNED, 1));
        new DiceSelectionController(game, one, new DescriptionView(card), this::tune).open();
    }

    private void tune(List<Element> dice) {
        game.engine.tune(game.me, dice.getFirst());
        game.submit(new TrashCard(game.me.seat, card));
    }
}
