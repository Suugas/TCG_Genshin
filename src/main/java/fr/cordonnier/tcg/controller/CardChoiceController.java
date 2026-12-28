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

/** Masters of the Night-Wind : une carte parmi trois. */
public class CardChoiceController {
    private final GameController game;
    private final List<CardInfo> offer;
    private CardInfo chosen;

    public CardChoiceController(GameController game, List<CardInfo> offer) {
        this.game = game;
        this.offer = offer;
    }

    public void open() {
        CardSelectorView view = new CardSelectorView("Choose a card");
        for (CardInfo card : offer) {
            CardView v = new CardView(card, 120);
            v.setOnMouseClicked(e -> choose(view, v));
            view.cards.getChildren().add(v);
        }
        view.valid.setOnAction(e -> confirm());
        game.openOverlay(view);
    }

    private void choose(CardSelectorView view, CardView card) {
        view.cards.getChildren().forEach(n -> n.setStyle(""));
        card.setStyle("-fx-effect: dropshadow(three-pass-box, gold, 3, 1.0, 0, 0);");
        chosen = card.getCard();
        view.description.show(chosen);
    }

    private void confirm() {
        if (chosen == null) return;
        game.engine.chooseCard(chosen);
        game.closeOverlay();
        game.refresh();
    }
}
