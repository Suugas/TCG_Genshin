package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.models.effect.Effect;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import fr.cordonnier.tcg.utils.*;

public class EffectView extends StackPane {
    public EffectView(Effect e) {

        StackPane eff = this;
        ImageView iv = new ImageView(ImageCache.getImage(e.getIcon()));
        iv.setFitWidth(30);
        iv.setPreserveRatio(true);

        Label effectTxt;
        boolean condition = (e.getDuration() == -1);
        if (condition) effectTxt = new Label("" + e.getValue());
        else effectTxt = new Label("" + e.getDuration());

        effectTxt.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-effect: dropshadow(three-pass-box, black, 1, 1.0, 0, 0);"
        );
        StackPane.setMargin(effectTxt, new Insets(0, -25, -7, 0));

        eff.getChildren().addAll(iv, effectTxt);
        eff.setAlignment(Pos.BOTTOM_CENTER);
        StackPane.setMargin(eff, new Insets(0, 0, -20, 0));
    }
}
