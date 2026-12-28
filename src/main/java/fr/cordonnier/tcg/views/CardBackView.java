package fr.cordonnier.tcg.views;

import javafx.scene.layout.StackPane;

public class CardBackView extends StackPane {
    public CardBackView(double width) {
        getChildren().add(Images.of("/images/cards/verso_card.png", width, "?"));
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }
}
