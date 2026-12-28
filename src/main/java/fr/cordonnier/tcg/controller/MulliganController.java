package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.Ready;
import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import fr.cordonnier.tcg.views.*;
import java.util.*;

/** Choix des cartes de départ à remettre dans la pioche. */
public class MulliganController {
    private final GameController game;
    private final CardSelectorView view = new CardSelectorView("Cartes à remplacer");
    private final List<CardView> cards = new ArrayList<>();
    private final Set<CardView> selected = new HashSet<>();

    public MulliganController(GameController game) { this.game = game; }

    public void open() {
        for (CardInfo card : game.me.hand) {
            CardView v = new CardView(card, 110, card.cost);
            v.setOnMouseClicked(e -> toggle(v));
            cards.add(v);
        }
        view.items.getChildren().setAll(cards);
        view.addButton("Confirmer").setOnAction(e -> confirm());
        game.view.openOverlay(view);
    }

    private void toggle(CardView card) {
        if (!selected.remove(card)) selected.add(card);
        card.select(selected.contains(card));
    }

    private void confirm() {
        if (!game.canAct()) return;
        game.engine.mulligan(game.me, selected.stream().map(CardView::getCard).toList());
        game.submit(new Ready(game.me.seat));
    }
}
