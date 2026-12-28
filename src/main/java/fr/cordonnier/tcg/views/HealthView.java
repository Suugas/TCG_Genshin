package fr.cordonnier.tcg.views;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class HealthView extends StackPane {
    private final Label value = new Label();

    public HealthView() {
        value.setStyle(Images.OUTLINED + "-fx-font-size: 22px;");
        getChildren().addAll(Images.of("/images/cards/characters/hud/Genius_Invokation_TCG_Health.png", 38, "PV"), value);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }

    public void update(int pv) { value.setText(String.valueOf(pv)); }
}
