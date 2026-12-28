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

/** Ferme le menu et les halos en gardant la description affichée. */
public class InfoCardButtonController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CardView card;
    private final ActionMenuView menu;

    public InfoCardButtonController(GameController game, CardView card, ActionMenuView menu) {
        this.game = game;
        this.card = card;
        this.menu = menu;
    }

    @Override
    public void handle(MouseEvent event) {
        event.consume();
        game.board.reset();
        game.view.setCell(new DescriptionView(card.getCard()), 1, GameView.BOTTOM_HAND);
    }
}
