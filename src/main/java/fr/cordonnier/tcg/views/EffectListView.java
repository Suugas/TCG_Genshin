package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.character.Character;
import fr.cordonnier.tcg.models.effect.Effect;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;

public class EffectListView extends FlowPane {
    public EffectListView(Character c) {

        FlowPane boiteEffect = this;
        boiteEffect.setHgap(2);
        boiteEffect.setVgap(2);
        boiteEffect.setPrefWrapLength(50);
        boiteEffect.setAlignment(Pos.BOTTOM_LEFT);
        StackPane.setMargin(boiteEffect, new Insets(0, 0, -25, 0));

        boiteEffect.getChildren().clear();

        for(Effect e: c.getListEffect()){
            boiteEffect.getChildren().add(new EffectView(e));
        }

    }
}
