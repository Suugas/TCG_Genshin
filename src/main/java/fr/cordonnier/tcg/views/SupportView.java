package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Support;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;

public class SupportView extends StackPane {
    public SupportView(Support support) {
        Label counter = new Label(String.valueOf(support.counter));
        counter.setStyle(Images.OUTLINED + "-fx-font-size: 20px;");
        getChildren().addAll(Images.of("/images/cards/cards/Support/" + support.card.id + "_Card.png", 75, support.card.title), counter);
        setAlignment(counter, Pos.TOP_RIGHT);
        setMinSize(75, 105);
        setMaxSize(75, 105);
        Tooltip.install(this, new Tooltip(support.card.title + " : " + support.card.description));
    }
}
