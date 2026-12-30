package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class InfoCardButtonController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.cards.Card card;
    private final fr.cordonnier.tcg.models.Player p;
    private final javafx.scene.layout.StackPane layout;
    private final javafx.scene.layout.VBox menu;

    public InfoCardButtonController(fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.cards.Card card, fr.cordonnier.tcg.models.Player p, javafx.scene.layout.StackPane layout, javafx.scene.layout.VBox menu) {
        this.engine = engine;
        this.card = card;
        this.p = p;
        this.layout = layout;
        this.menu = menu;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            engine.board().cardClicked = false;
            System.out.println("TODO : Afficher les détails de la carte " + card.getName());
            // On peut fermer le menu après avoir cliqué, si tu le souhaites :
            engine.board().removeIndicSummons();
            engine.board().removeIndic3000(p);
            layout.getChildren().remove(menu);
            e.consume();
    }
}
