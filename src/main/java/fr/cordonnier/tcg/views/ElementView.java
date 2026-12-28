package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Element;
import javafx.scene.layout.StackPane;

public class ElementView extends StackPane {
    public ElementView(Element element) {
        String name = element.name().toLowerCase();
        getChildren().add(Images.of("/images/elements/" + name + "-element.png", 24, name));
    }
}
