package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.EndRound;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import java.util.List;

public class EndRoundController implements EventHandler<ActionEvent> {
    private final GameController game;

    public EndRoundController(GameController game) { this.game = game; }

    @Override
    public void handle(ActionEvent event) {
        game.submit(new EndRound(game.me.seat, List.copyOf(game.me.dice)));
    }
}
