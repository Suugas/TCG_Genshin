package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameState.Phase;
import fr.cordonnier.tcg.modelsBis.commands.ChooseCharacter;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.views.CharacterView;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import java.util.List;

/** Clic sur un de ses personnages : cible, choix initial, remplacement ou changement. */
public class CharacterViewController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CharacterView view;
    private final int index;

    public CharacterViewController(GameController game, CharacterView view, int index) {
        this.game = game;
        this.view = view;
        this.index = index;
    }

    @Override
    public void handle(MouseEvent event) {
        if (!game.canAct()) return;
        if (game.targeting != null) {
            ValidCardButtonController.play(game, game.targeting, index);
            return;
        }
        ChooseCharacter command = new ChooseCharacter(game.me.seat, game.me.fighters.get(index).id());
        if (!game.engine.isLegal(command)) return;
        if (game.engine.state().phase == Phase.SELECT || game.engine.needsChoice(game.me)) {
            game.submit(command);
        } else if (view.hasAction()) {
            view.hideAction();
        } else {
            offerSwitch(command);
        }
    }

    private void offerSwitch(ChooseCharacter command) {
        List<Cost> cost = game.engine.switchCost(game.me);
        Button button = new Button("⇄ Changer (" + Costs.diceCount(cost) + ")");
        button.setDisable(!Costs.canPay(game.me.dice, cost));
        button.setOnAction(e -> game.pay(cost, "Changer de personnage", () -> game.submit(command)));
        view.showAction(button);
    }
}
