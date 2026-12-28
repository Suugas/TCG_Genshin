package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Contenu d'un deck : personnages puis cartes. */
public class DeckView extends VBox {
    public final HBox characters = new HBox(20);
    public final FlowPane cards = new FlowPane(8, 8);

    public DeckView() {
        super(20);
        characters.setAlignment(Pos.CENTER);
        cards.setAlignment(Pos.CENTER);
        getChildren().addAll(characters, cards);
    }
}
