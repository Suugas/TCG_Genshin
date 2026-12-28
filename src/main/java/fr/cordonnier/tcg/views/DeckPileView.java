package fr.cordonnier.tcg.views;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class DeckPileView extends StackPane {
    private final Label count = new Label();

    public DeckPileView() {
        count.setStyle(Images.OUTLINED + "-fx-font-size: 20px;");
        getChildren().addAll(new CardBackView(60), count);
    }

    public void update(int cards) { count.setText(String.valueOf(cards)); }
}
