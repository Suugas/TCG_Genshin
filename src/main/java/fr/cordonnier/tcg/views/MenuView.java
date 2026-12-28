package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class MenuView extends VBox {
    public final Button play = new Button("JOUER EN LIGNE");
    public final Button customise = new Button("CUSTOMISATION");

    public MenuView() {
        super(30);
        for (Button b : new Button[]{play, customise}) b.setStyle("-fx-font-size: 36px; -fx-min-width: 420;");
        getChildren().addAll(play, customise);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #c88c56;");
    }
}
