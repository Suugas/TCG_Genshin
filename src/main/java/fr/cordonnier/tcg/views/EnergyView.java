package fr.cordonnier.tcg.views;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class EnergyView extends VBox {
    public EnergyView() {
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }

    public void update(int energy, int max) {
        getChildren().clear();
        for (int i = 0; i < max; i++) {
            Label star = new Label(i < energy ? "★" : "☆");
            star.setStyle(Images.OUTLINED + "-fx-font-size: 20px; -fx-text-fill: gold;");
            getChildren().add(star);
        }
    }
}
