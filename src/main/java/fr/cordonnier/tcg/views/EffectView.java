package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.List;

public class EffectView extends StackPane {
    public EffectView(Effect effect) {
        ImageView iv = Images.width(iconPath(effect.type), 30);
        Label text = Images.outlined("" + effect.value, 15);
        setMargin(text, new Insets(0, -25, -7, 0));
        getChildren().addAll(iv, text);
        setAlignment(Pos.BOTTOM_CENTER);
    }

    private static String iconPath(EffectType type) {
        return switch (type) {
            case Called_In_For_Cleanup, Flower_Feather, WORKOUT -> "/images/effect/Icon_Buff.png";
            default -> "/images/effect/Icon_" + type.name() + ".png";
        };
    }
}
