package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppAction5Controller implements EventHandler<javafx.event.ActionEvent> {
    private final javafx.scene.control.TextField nomDeck;
    private final javafx.scene.layout.VBox container;
    private final javafx.stage.Stage popup;
    private final fr.cordonnier.tcg.App owner;

    public AppAction5Controller(javafx.scene.control.TextField nomDeck, javafx.scene.layout.VBox container, javafx.stage.Stage popup, fr.cordonnier.tcg.App owner) {
        this.nomDeck = nomDeck;
        this.container = container;
        this.popup = popup;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.event.ActionEvent e) {
            Deck newDeck = new Deck(owner, nomDeck.getText());
            owner.listDecks.add(newDeck);
            owner.updateDeckList(container);
            owner.rafraichirInterfaceDeck(newDeck);
            popup.close();
    }
}
