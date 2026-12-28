package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.Effect;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;

public class EffectView extends StackPane {
    public EffectView(Effect effect) {
        String name = effect.type.name();
        Label value = new Label(effect.value > 0 ? String.valueOf(effect.value) : "");
        value.setStyle(Images.OUTLINED);
        getChildren().addAll(Images.of("/images/effect/Icon_" + name + ".png", 22, name.substring(0, 2)), value);
        Tooltip.install(this, new Tooltip(name.replace('_', ' ')));
    }
}
