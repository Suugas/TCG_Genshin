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
import javafx.scene.paint.Color;

/** Phase de lancer en 3D : une relance des dés cliqués, puis validation. */
public class RollController {
    private final GameController game;
    private final DiceRollView view;
    private final List<Die3DView> dice = new ArrayList<>();
    private final Set<Integer> selected = new LinkedHashSet<>();
    private boolean confirmed;
    private int arrived;

    public RollController(GameController game) {
        this.game = game;
        this.view = new DiceRollView(game.view.getWidth(), game.view.getHeight());
    }

    public void open() {
        double w = game.view.getWidth(), h = game.view.getHeight();
        int guaranteed = game.engine.guaranteedDice(game.me);
        int thrown = game.me.dice.size() - guaranteed;
        view.confirm.setOnAction(e -> confirm());
        game.openOverlay(view);
        for (int i = 0; i < game.me.dice.size(); i++) {
            Die3DView die = new Die3DView(game.me.dice.get(i));
            dice.add(die);
            view.world.getChildren().add(die);
            double x = (i % 4 - 1.5) * 200, y = 80 + (i / 4) * 85;
            if (i < guaranteed) {
                die.setTranslateX(x);
                die.setTranslateY(y);
                die.showFace();
                die.tint(Color.CYAN);
                continue;
            }
            int index = i;
            die.throwTo(w / 2 + 400 + (Math.random() - 0.5) * 150, h / 2 + 400 + (Math.random() - 0.5) * 150,
                    x + (Math.random() - 0.5) * 60, y + (Math.random() - 0.5) * 60, () -> landed(die, index, thrown));
        }
        if (thrown == 0) view.ready();
    }

    private void landed(Die3DView die, int index, int thrown) {
        die.setOnMouseClicked(e -> toggle(die, index));
        if (++arrived == thrown) view.ready();
    }

    private void toggle(Die3DView die, int index) {
        if (confirmed) return;
        boolean on = !selected.remove(index) && selected.add(index);
        die.tint(on ? Color.rgb(200, 100, 100) : Color.WHITE);
    }

    private void confirm() {
        confirmed = true;
        view.confirm.setDisable(true);
        view.confirm.setText("Prêt !");
        if (selected.isEmpty()) {
            send();
            return;
        }
        game.engine.reroll(game.me, selected);
        int[] done = {0};
        for (int i : selected) {
            dice.get(i).tint(Color.WHITE);
            dice.get(i).rethrow(game.me.dice.get(i), () -> rethrown(++done[0]));
        }
    }

    private void rethrown(int count) {
        if (count == selected.size()) later();
    }

    private void later() {
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1));
        pause.setOnFinished(e -> send());
        pause.play();
    }

    /** Si une animation adverse est en cours, on réessaie juste après. */
    private void send() {
        if (!game.submit(new Ready(game.me.seat)) && !game.canAct()) later();
    }
}
