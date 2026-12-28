package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.commands.TrashCard;
import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.views.*;
import javafx.scene.control.Button;
import java.util.*;

/** Sélection de dés pour payer un coût ou convertir un dé. */
public class DiceSelectionController {
    private final GameController game;
    private final DiceSelectorView view;
    private final List<Cost> costs;
    private final CardInfo trashed;
    private final Runnable then;
    private final Set<Integer> selected = new LinkedHashSet<>();
    private Button confirm;

    public DiceSelectionController(GameController game, List<Cost> costs, String title, Runnable then) {
        this(game, costs, null, title, then);
    }

    public DiceSelectionController(GameController game, CardInfo trashed, String title) {
        this(game, List.of(Cost.of(Element.UNALIGNED, 1)), trashed, title, null);
    }

    private DiceSelectionController(GameController game, List<Cost> costs, CardInfo trashed, String title, Runnable then) {
        this.game = game;
        this.costs = costs;
        this.trashed = trashed;
        this.then = then;
        this.view = new DiceSelectorView(title);
    }

    public void open() {
        for (Cost c : costs) if (c.element() != Element.ENERGY) view.buttons.getChildren().add(new CostView(c, false));
        for (int i = 0; i < game.me.dice.size(); i++) {
            DiceView die = new DiceView(game.me.dice.get(i), 56);
            int index = i;
            die.setOnMouseClicked(e -> toggle(die, index));
            view.items.getChildren().add(die);
        }
        confirm = view.addButton("Valider");
        confirm.setDisable(true);
        confirm.setOnAction(e -> confirm());
        view.addButton("Annuler").setOnAction(e -> game.view.closeOverlay());
        game.view.openOverlay(view);
    }

    private void toggle(DiceView die, int index) {
        if (!selected.remove(index) && selected.size() < Costs.diceCount(costs)) selected.add(index);
        die.select(selected.contains(index));
        confirm.setDisable(!Costs.paysExactly(selection(), costs));
    }

    private List<Element> selection() {
        return selected.stream().map(game.me.dice::get).toList();
    }

    private void confirm() {
        game.view.closeOverlay();
        List<Element> dice = selection();
        if (trashed != null) {
            game.engine.tune(game.me, dice.getFirst());
            game.submit(new TrashCard(game.me.seat, trashed));
        } else if (game.canAct()) {
            game.engine.pay(game.me, dice);
            then.run();
        }
    }
}
