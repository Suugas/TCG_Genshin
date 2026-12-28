package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Element;
import javafx.scene.layout.FlowPane;
import java.util.List;

public class DicePoolView extends FlowPane {
    public DicePoolView() {
        super(4, 4);
        setPrefWrapLength(150);
        setMaxWidth(150);
    }

    public void update(List<Element> dice) {
        getChildren().setAll(dice.stream().map(d -> new DiceView(d, 30)).toList());
    }
}
