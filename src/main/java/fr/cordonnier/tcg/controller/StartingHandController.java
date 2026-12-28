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
import javafx.animation.FadeTransition;
import javafx.util.Duration;

/** Main de départ : distribution animée et choix des cartes à remplacer. */
public class StartingHandController {
    private final GameController game;
    private final StartingHandView view;
    private final Set<CardView> discarded = new LinkedHashSet<>();

    public StartingHandController(GameController game) {
        this.game = game;
        this.view = new StartingHandView(game.view.getHeight());
    }

    public void open() {
        List<CardView> cards = new ArrayList<>();
        for (CardInfo card : game.me.hand) {
            CardView v = new CardView(card, 133);
            v.setOpacity(0);
            v.setOnMouseClicked(e -> toggle(v));
            cards.add(v);
        }
        view.cards.getChildren().addAll(cards);
        view.valid.setOnAction(e -> confirm());
        game.openOverlay(view);
        view.applyCss();
        view.layout();
        game.view.deal(view, cards, this::showButtons);
    }

    private void showButtons() {
        FadeTransition fade = new FadeTransition(Duration.millis(500), view.ui);
        fade.setToValue(1.0);
        fade.play();
    }

    private void toggle(CardView card) {
        if (discarded.remove(card)) {
            card.setStyle("");
            card.setTranslateY(0);
        } else if (discarded.size() < 5) {
            discarded.add(card);
            card.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0.8, 0, 0);");
            card.setTranslateY(-20);
        }
        view.description.show(card.getCard());
    }

    private void confirm() {
        if (!game.canAct()) return;
        game.hold(true);
        view.valid.setDisable(true);
        view.valid.setText("En attente de l'adversaire...");
        view.title.setOpacity(0.3);
        view.description.setVisible(false);
        view.cardLayer.getChildren().remove(view.cards);
        List<CardInfo> returned = discarded.stream().map(CardView::getCard).toList();
        game.engine.mulligan(game.me, returned);
        List<CardInfo> drawn = List.copyOf(game.me.hand.subList(game.me.hand.size() - returned.size(), game.me.hand.size()));
        game.view.drawCards(drawn, this::ready);
    }

    private void ready() {
        game.hold(false);
        game.submit(new Ready(game.me.seat));
    }
}
