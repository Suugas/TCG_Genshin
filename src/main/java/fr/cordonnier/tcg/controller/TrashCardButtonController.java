package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class TrashCardButtonController implements EventHandler<ActionEvent> {
    private final GameController game;
    private final CardInfo card;

    public TrashCardButtonController(GameController game, CardInfo card) {
        this.game = game;
        this.card = card;
    }

    @Override
    public void handle(ActionEvent event) {
        event.consume();
        new DiceSelectionController(game, card, "Choisissez le dé à convertir").open();
    }
}
