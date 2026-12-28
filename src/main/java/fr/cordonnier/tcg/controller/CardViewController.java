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

/** Clic sur une carte de la main : halos sur les cibles, menu et description. */
public class CardViewController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CardView card;

    public CardViewController(GameController game, CardView card) {
        this.game = game;
        this.card = card;
    }

    @Override
    public void handle(MouseEvent event) {
        boolean open = game.board.openCard != card;
        game.board.reset();
        if (!open) return;
        CardInfo info = card.getCard();
        if (game.engine.state().phase == Phase.ACTION) game.view.setCell(new DescriptionView(info), 1, GameView.BOTTOM_HAND);
        if (!game.canAct() || !game.engine.isTurnOf(game.me)) return;
        game.board.openCard = card;
        showTargets(info);
        showMenu(info);
    }

    private void showTargets(CardInfo info) {
        if (info.kind == CardInfo.Kind.SUPPORT) {
            IndicatorView halo = new IndicatorView();
            halo.setOnMouseClicked(e -> play(game, info, -1));
            game.board.addIndicator(halo, 1, 2);
        } else if (info.target == CardInfo.Target.CHARACTER) {
            for (int i = 0; i < game.me.fighters.size(); i++)
                if (game.engine.canPlay(game.me, info, i)) halo(game.board.character(i), info, i);
        } else if (info.target == CardInfo.Target.SUMMON) {
            for (int i = 0; i < game.me.summons.size(); i++) halo(game.board.summon(i), info, i);
        }
    }

    private void halo(javafx.scene.layout.StackPane target, CardInfo info, int index) {
        IndicatorView halo = new IndicatorView();
        halo.setMaxSize(target.getWidth(), target.getHeight());
        halo.setOnMouseClicked(new TargetController(game, info, index));
        game.board.addTemporary(target, halo);
    }

    private void showMenu(CardInfo info) {
        ActionMenuView menu = new ActionMenuView();
        menu.valid.setOnMouseClicked(new ValidCardButtonController(game, info));
        menu.info.setOnMouseClicked(new InfoCardButtonController(game, card, menu));
        menu.delete.setOnMouseClicked(new TrashCardButtonController(game, info));
        game.board.addTemporary(card, menu);
    }

    /** Vérifie, fait payer puis envoie la carte. */
    static void play(GameController game, CardInfo card, int target) {
        if (!game.canAct() || !game.engine.canPlay(game.me, card, target)) return;
        List<Cost> cost = game.engine.cardCost(game.me, card);
        if (!Costs.canPay(game.me.dice, cost)) return;
        UseCard command = new UseCard(game.me.seat, card, target);
        game.board.reset();
        if (Costs.diceCount(cost) == 0) game.submit(command);
        else new DiceSelectionController(game, cost, new DescriptionView(card), dice -> pay(game, dice, command)).open();
    }

    private static void pay(GameController game, List<Element> dice, Command command) {
        game.engine.pay(game.me, dice);
        game.submit(command);
    }
}
