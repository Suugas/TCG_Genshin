package fr.cordonnier.tcg.controller;

import fr.cordonnier.tcg.views.*;
import fr.cordonnier.tcg.modelsBis.commands.*;
import fr.cordonnier.tcg.models.*;
import fr.cordonnier.tcg.models.cards.Card;
import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;
import fr.cordonnier.tcg.models.jeu.*;
import javafx.event.EventHandler;

public class JeuCoopMouseClicked3Controller implements EventHandler<javafx.scene.input.MouseEvent> {
    private final java.util.List<fr.cordonnier.tcg.models.cards.Card> cardclicked;
    private final fr.cordonnier.tcg.models.cards.Card c;
    private final int nbCads;
    private final javafx.scene.layout.StackPane card;
    private final javafx.scene.text.Text title;
    private final javafx.scene.text.Text texte;
    private final javafx.scene.layout.VBox description;

    public JeuCoopMouseClicked3Controller(java.util.List<fr.cordonnier.tcg.models.cards.Card> cardclicked, fr.cordonnier.tcg.models.cards.Card c, int nbCads, javafx.scene.layout.StackPane card, javafx.scene.text.Text title, javafx.scene.text.Text texte, javafx.scene.layout.VBox description) {
        this.cardclicked = cardclicked;
        this.c = c;
        this.nbCads = nbCads;
        this.card = card;
        this.title = title;
        this.texte = texte;
        this.description = description;
    }

    @Override
    public void handle(javafx.scene.input.MouseEvent event) {
                if (!cardclicked.contains(c) && cardclicked.size()<nbCads) {
                    card.setStyle("-fx-effect: dropshadow(three-pass-box, gold, 3, 1.0, 0, 0);");
                    cardclicked.add(c);
                }else {
                    card.setStyle("");
                    cardclicked.remove(c);
                }
                // Description de la carte
                title.setText(c.getName());
                texte.setText(c.description);
                description.setVisible(true);
    }
}
