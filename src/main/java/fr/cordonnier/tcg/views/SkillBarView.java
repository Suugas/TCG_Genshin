package fr.cordonnier.tcg.views;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;

public class SkillBarView extends HBox {
    public SkillBarView() {
        super(12);
        setAlignment(Pos.CENTER);
        setMinHeight(70);
    }
}
