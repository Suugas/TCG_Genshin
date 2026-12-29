package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppAction4Controller implements EventHandler<javafx.event.ActionEvent> {
    private final fr.cordonnier.tcg.App owner;

    public AppAction4Controller(fr.cordonnier.tcg.App owner) {
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            for (Deck d : owner.listDecks) d.saveDeck();
            owner.cardVbox.getChildren().clear();
            owner.caracHbox.getChildren().clear();
            owner.nomDeck = new Label();
            owner.showMenu();
    }
}
