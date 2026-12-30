package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.modelsBis.GameEngine;

import fr.cordonnier.tcg.models.Player;
import fr.cordonnier.tcg.models.cards.Card;
import fr.cordonnier.tcg.models.cards.EquipementCard;
import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;
import fr.cordonnier.tcg.utils.*;
import fr.cordonnier.tcg.views.*;

public class ValidCardButtonController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.cards.Card card;
    private final fr.cordonnier.tcg.models.Player p;
    private final fr.cordonnier.tcg.modelsBis.GameEngine engine;

    public ValidCardButtonController(fr.cordonnier.tcg.models.cards.Card card, fr.cordonnier.tcg.models.Player p, fr.cordonnier.tcg.modelsBis.GameEngine engine) {
        this.card = card;
        this.p = p;
        this.engine = engine;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
            engine.playCard(p, card, null, null);
            e.consume();
    }
}
