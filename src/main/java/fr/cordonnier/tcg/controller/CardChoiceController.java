package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import fr.cordonnier.tcg.views.*;
import java.util.List;

/** Masters of the Night-Wind : une carte parmi trois. */
public class CardChoiceController {
    private final GameController game;
    private final List<CardInfo> offer;

    public CardChoiceController(GameController game, List<CardInfo> offer) {
        this.game = game;
        this.offer = offer;
    }

    public void open() {
        CardSelectorView view = new CardSelectorView("Choisissez une carte");
        for (CardInfo card : offer) {
            CardView v = new CardView(card, 120, card.cost);
            v.setOnMouseClicked(e -> choose(card));
            view.items.getChildren().add(v);
        }
        game.view.openOverlay(view);
    }

    private void choose(CardInfo card) {
        game.engine.chooseCard(card);
        game.closeOverlay();
        game.refresh();
    }
}
