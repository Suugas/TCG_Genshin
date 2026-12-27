package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public class ValidCardButtonController implements EventHandler<MouseEvent> {
    private Player player;
    private Card card;

    public ValidCardButtonController(Player player, Card card) {
        this.player = player;
        this.card = card;
    }

    @Override
    public void handle(MouseEvent event) {
        card.executerCarte(player, jeu, null, null);
        event.consume();
    }
}
