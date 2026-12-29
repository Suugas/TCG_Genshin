package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.Cost;
import fr.cordonnier.tcg.models.Element;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;

public class CostIconView extends StackPane {
    public CostIconView(Cost cost) {

        ImageView iv = cost.getElement().getVisualCost();
        if (cost.getElement() == Element.OMNI) iv.setFitWidth(36);
        else iv.setFitWidth(40);
        iv.setPreserveRatio(true);
        Label c = new Label("" + cost.getQte());
        c.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 25px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 0.5, 0.5, 0, 0);"
        );
        getChildren().addAll(iv, c);
    }

    public CostIconView(Cost cost, boolean reduit) {

        ImageView iv = cost.getElement().getVisualCost();
        if (cost.getElement() == Element.OMNI) iv.setFitWidth(36);
        else iv.setFitWidth(40);
        iv.setPreserveRatio(true);

        String couleur = reduit ? "#00ff88" : "white"; // vert si réduit, blanc sinon

        Label c = new Label("" + cost.getQte());
        c.setStyle(
                "-fx-text-fill: " + couleur + ";" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 25px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 0.5, 0.5, 0, 0);"
        );
        getChildren().addAll(iv, c);
    }
}
