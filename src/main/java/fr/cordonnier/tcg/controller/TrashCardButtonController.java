package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.GameEvent;
import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.SupportCard;
import java.util.ArrayList;
import java.util.List;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class TrashCardButtonController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final javafx.scene.layout.StackPane layout;
    private final javafx.scene.layout.VBox menu;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.models.cards.Card card;

    public TrashCardButtonController(javafx.scene.layout.StackPane layout, javafx.scene.layout.VBox menu, fr.cordonnier.tcg.modelsBis.GameEngine engine, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.models.cards.Card card) {
        this.layout = layout;
        this.menu = menu;
        this.engine = engine;
        this.p = p;
        this.card = card;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            // On ferme le petit menu d'abord
            layout.getChildren().remove(menu);
            engine.board().removeIndicSummons();
            engine.board().removeIndic3000(p);
            engine.board().cardClicked = false;

            // On vérifie s'il a ASSEZ de dés au total avant même d'ouvrir la fenêtre
            engine.discardCard(p, card);
            e.consume();
    }
}
