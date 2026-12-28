package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.Ready;
import fr.cordonnier.tcg.views.*;
import javafx.scene.control.Button;
import java.util.*;

/** Phase de lancer : une relance des dés sélectionnés, puis validation. */
public class RollController {
    private final GameController game;
    private final DiceSelectorView view = new DiceSelectorView("Sélectionnez les dés à relancer");
    private final Set<Integer> selected = new HashSet<>();
    private boolean rerolled;

    public RollController(GameController game) { this.game = game; }

    public void open() {
        showDice();
        Button reroll = view.addButton("Relancer");
        reroll.setOnAction(e -> reroll(reroll));
        view.addButton("Garder ces dés").setOnAction(e -> game.submit(new Ready(game.me.seat)));
        game.view.openOverlay(view);
    }

    private void showDice() {
        view.items.getChildren().clear();
        for (int i = 0; i < game.me.dice.size(); i++) {
            DiceView die = new DiceView(game.me.dice.get(i), 64);
            int index = i;
            die.setOnMouseClicked(e -> toggle(die, index));
            view.items.getChildren().add(die);
        }
    }

    private void toggle(DiceView die, int index) {
        if (rerolled) return;
        if (!selected.remove(index)) selected.add(index);
        die.select(selected.contains(index));
    }

    private void reroll(Button button) {
        game.engine.reroll(game.me, selected);
        rerolled = true;
        button.setDisable(true);
        showDice();
    }
}
