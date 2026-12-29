package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.Cost;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import fr.cordonnier.tcg.utils.*;

public class CostView extends VBox {
    public CostView(List<Cost> costs) {

        VBox res = this;
        for (Cost c : costs) {
            ImageView iv = c.getElement().getVisualCost();
            iv.setFitWidth(50);
            iv.setPreserveRatio(true);
            Label cLabel = new Label("" + c.getQte());
            cLabel.setStyle("-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 40px;" +
                    "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
            );
            StackPane.setAlignment(cLabel, Pos.CENTER);
            StackPane cost = new StackPane(iv, cLabel);
            cost.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            res.getChildren().add(cost);
        }
    }
}
