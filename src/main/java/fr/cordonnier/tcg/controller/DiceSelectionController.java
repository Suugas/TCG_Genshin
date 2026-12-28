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
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import java.util.function.Consumer;

/** Volet de sélection des dés pour payer un coût. */
public class DiceSelectionController {
    private final GameController game;
    private final List<Cost> costs;
    private final Node description;
    private final Consumer<List<Element>> then;
    private final Set<Integer> selected = new LinkedHashSet<>();

    public DiceSelectionController(GameController game, List<Cost> costs, Node description, Consumer<List<Element>> then) {
        this.game = game;
        this.costs = costs;
        this.description = description;
        this.then = then;
    }

    public void open() {
        game.board.reset();
        game.view.hideBoard();
        DiceSelectorView window = new DiceSelectorView(game.view.getHeight());
        for (int i = 0; i < game.me.dice.size(); i++) {
            DiceView die = new DiceView(game.me.dice.get(i));
            int index = i;
            die.setOnMouseClicked(e -> toggle(die, index));
            window.dices.getChildren().add(die);
        }
        window.close.setOnMouseClicked(e -> close());
        window.valid.setOnAction(e -> confirm());
        StackPane side = new StackPane(description);
        StackPane.setAlignment(side, Pos.TOP_LEFT);
        StackPane.setMargin(side, new Insets(0, 0, 0, javafx.stage.Screen.getPrimary().getBounds().getWidth() / 10));
        side.setMaxSize(300, 600);
        game.openOverlay(new StackPaneHolder(side, window));
    }

    private void toggle(DiceView die, int index) {
        if (!selected.remove(index) && selected.size() < Costs.diceCount(costs)) selected.add(index);
        die.select(selected.contains(index));
    }

    private void close() {
        game.closeOverlay();
        game.refresh();
    }

    private void confirm() {
        List<Element> dice = selected.stream().map(game.me.dice::get).toList();
        if (!Costs.paysExactly(dice, costs)) return;
        close();
        then.accept(dice);
    }
}
