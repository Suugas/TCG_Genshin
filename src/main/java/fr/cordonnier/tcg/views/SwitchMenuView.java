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

public class SwitchMenuView extends VBox {
    public final ImageView reload = Images.width("/images/reload.png", 35);

    public SwitchMenuView() {
        reload.setCursor(Cursor.HAND);
        getChildren().add(reload);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");
    }
}
