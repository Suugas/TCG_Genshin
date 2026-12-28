package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Element;
import javafx.scene.layout.StackPane;

public class DiceView extends StackPane {
    public DiceView(Element face, double size) {
        String name = face.name().toLowerCase();
        getChildren().add(Images.of("/images/dices/faces/" + name + "_face.png", size, name));
        setMinSize(size, size);
        setMaxSize(size, size);
        select(false);
    }

    public void select(boolean selected) {
        setStyle("-fx-border-width: 3; -fx-border-radius: 6; -fx-cursor: hand; -fx-border-color: "
                + (selected ? "gold" : "transparent") + ";");
    }
}
