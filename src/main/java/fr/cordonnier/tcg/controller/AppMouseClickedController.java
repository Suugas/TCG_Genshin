package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import java.awt.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.*;
import fr.cordonnier.tcg.utils.*;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import fr.cordonnier.tcg.*;
import javafx.event.EventHandler;

public class AppMouseClickedController implements EventHandler<javafx.scene.input.MouseEvent> {
    private final fr.cordonnier.tcg.models.Deck d;
    private final fr.cordonnier.tcg.models.Player p;
    private final javafx.scene.control.Button b;
    private final javafx.stage.Stage popup;
    private final fr.cordonnier.tcg.App owner;

    public AppMouseClickedController(fr.cordonnier.tcg.models.Deck d, fr.cordonnier.tcg.models.Player p, javafx.scene.control.Button b, javafx.stage.Stage popup, fr.cordonnier.tcg.App owner) {
        this.d = d;
        this.p = p;
        this.b = b;
        this.popup = popup;
        this.owner = owner;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent e) {
                Deck deckCopie = d.clonerPourJoueur();
                p.setDeck(deckCopie);
                p.creerPioche();
                if (p == owner.p1) {
                    System.out.println(d + "\n" + owner.p1.getDeck() + "\n###########################################");
                    owner.vBSelectDeck1.getChildren().clear();
                    owner.vBSelectDeck1.getChildren().addAll(p.getDeck().affichageDeck(), b);
                    popup.close();
                } else {
                    owner.vBSelectDeck2.getChildren().clear();
                    owner.vBSelectDeck2.getChildren().addAll(p.getDeck().affichageDeck(), b);
                    popup.close();
                }
    }
}
