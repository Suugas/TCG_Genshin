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

/** Icône surmontée d'un nombre, sur les invocations et soutiens. */
public class CounterView extends StackPane {
    public CounterView(ImageView icon, String value) {
        icon.setFitHeight(40);
        icon.setPreserveRatio(true);
        getChildren().addAll(icon, Images.outlined(value, 25));
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
    }
}
