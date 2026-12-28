package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

public class HandView extends HBox {
    public HandView() {
        super(8);
        setAlignment(Pos.CENTER);
        setMinHeight(150);
        setPrefHeight(150);
    }
}
