package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Cost;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class CostView extends StackPane {
    public CostView(Cost cost, boolean reduced) {
        String element = cost.element().name().toLowerCase();
        Label qte = new Label(String.valueOf(cost.qte()));
        qte.setStyle(Images.OUTLINED + "-fx-font-size: 16px;" + (reduced ? "-fx-text-fill: #00ff88;" : ""));
        getChildren().addAll(Images.of("/images/costs/" + element + "_Cost_1.png", 30, element), qte);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }
}
