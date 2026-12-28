package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import java.util.List;

/** Emplacements 2 x 2. */
public class SupportZoneView extends GridPane {
    public SupportZoneView() {
        setHgap(6);
        setVgap(6);
        setAlignment(Pos.CENTER);
        setMinSize(170, 225);
    }

    public void update(List<? extends Node> slots) {
        getChildren().clear();
        for (int i = 0; i < slots.size(); i++) add(slots.get(i), i % 2, i / 2);
    }
}
