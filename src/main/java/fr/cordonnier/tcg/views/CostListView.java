package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Cost;
import javafx.scene.layout.VBox;
import java.util.List;

public class CostListView extends VBox {
    public CostListView(List<Cost> costs, List<Cost> base) {
        for (Cost c : costs) getChildren().add(new CostView(c, !base.contains(c)));
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setMouseTransparent(true);
    }
}
