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

public class HealthView extends StackPane {
    private final Label value = Images.outlined("", 25);

    public HealthView() {
        getChildren().addAll(Images.height("/images/cards/characters/hud/Genius_Invokation_TCG_Health.png", 65), value);
    }

    public void update(int pv) { value.setText(String.valueOf(pv)); }
}
