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

/** Clic sur un de ses personnages : choix initial, remplacement ou bouton de changement. */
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
        ChooseCharacter command = new ChooseCharacter(game.me.seat, game.me.fighters.get(index).id());
        boolean open = game.board.openSwitch != view;
        game.board.reset();
        game.board.refreshSkills();
        if (!game.engine.isLegal(command)) return;
        if (game.engine.state().phase == Phase.SELECT || game.engine.needsChoice(game.me)) {
            game.submit(command);
            return;
        }
        if (!open) return;
        SwitchMenuView menu = new SwitchMenuView();
        menu.reload.setOnMouseClicked(new SwitchController(game, command));
        game.board.openSwitch = view;
        game.board.addTemporary(view, menu);
    }
}
