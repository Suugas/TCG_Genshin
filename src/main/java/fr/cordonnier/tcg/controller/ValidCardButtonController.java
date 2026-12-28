package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.UseCard;
import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class ValidCardButtonController implements EventHandler<ActionEvent> {
    private final GameController game;
    private final CardInfo card;

    public ValidCardButtonController(GameController game, CardInfo card) {
        this.game = game;
        this.card = card;
    }

    @Override
    public void handle(ActionEvent event) {
        event.consume();
        if (card.target == CardInfo.Target.NONE) {
            play(game, card, -1);
            return;
        }
        game.targeting = card;
        game.refresh();
    }

    /** Vérifie, fait payer puis envoie la carte. */
    static void play(GameController game, CardInfo card, int target) {
        if (!game.engine.canPlay(game.me, card, target)) return;
        game.pay(game.engine.cardCost(game.me, card), "Jouer " + card.title,
                () -> game.submit(new UseCard(game.me.seat, card, target)));
    }
}
