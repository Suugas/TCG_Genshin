package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

public class OpponentHandView extends HBox {
    public OpponentHandView() {
        super(-80);
        setAlignment(Pos.BOTTOM_LEFT);
        setTranslateY(-100);
    }
}
