package fr.cordonnier.tcg.views;

import javafx.scene.control.Button;

public class EndRoundButtonView extends Button {
    public EndRoundButtonView() {
        super("Finir la manche");
        setGraphic(Images.of("/images/next_turn_icon.png", 28, ""));
        setStyle("-fx-font-size: 16px;");
    }
}
