package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.state.Costs;
import fr.cordonnier.tcg.views.CardView;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;

/** Clic sur une carte de la main : description et menu d'actions. */
public class CardViewController implements EventHandler<MouseEvent> {
    private final GameController game;
    private final CardView card;

    public CardViewController(GameController game, CardView card) {
        this.game = game;
        this.card = card;
    }

    @Override
    public void handle(MouseEvent event) {
        boolean open = !card.hasMenu();
        game.view.mine.hand.getChildren().forEach(n -> ((CardView) n).hideMenu());
        game.view.description.setVisible(false);
        if (!open) return;
        game.view.description.show(card.getCard());
        if (!game.canAct() || !game.engine.isTurnOf(game.me)) return;
        Button valid = button("/images/valid.png", "Jouer");
        valid.setOnAction(new ValidCardButtonController(game, card.getCard()));
        valid.setDisable(!Costs.canPay(game.me.dice, game.engine.cardCost(game.me, card.getCard())));
        Button trash = button("/images/trash.png", "Échanger contre un dé");
        trash.setOnAction(new TrashCardButtonController(game, card.getCard()));
        trash.setDisable(game.me.dice.isEmpty());
        card.showMenu(valid, trash);
    }

    private static Button button(String path, String text) {
        Button b = new Button();
        var stream = CardViewController.class.getResourceAsStream(path);
        if (stream == null) b.setText(text);
        else {
            ImageView icon = new ImageView(new Image(stream, 26, 26, true, true));
            b.setGraphic((Node) icon);
        }
        b.setTooltip(new Tooltip(text));
        return b;
    }
}
