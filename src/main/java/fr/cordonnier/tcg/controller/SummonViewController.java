package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.state.CardInfo;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

/** Clic sur une invocation quand une carte attend une cible. */
public class SummonViewController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final int index;

    public SummonViewController(GameController game, int index) {
        this.game = game;
        this.index = index;
    }

    @Override
    public void handle(MouseEvent event) {
        if (!game.canAct() || game.targeting == null || game.targeting.target != CardInfo.Target.SUMMON) return;
        ValidCardButtonController.play(game, game.targeting, index);
    }
}
