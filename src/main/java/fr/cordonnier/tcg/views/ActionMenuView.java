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

/** Menu sur une carte : valider, informations, jeter. */
public class ActionMenuView extends VBox {
    public final ImageView valid = button("/images/valid.png");
    public final ImageView info = button("/images/info.png");
    public final ImageView delete = button("/images/trash.png");

    public ActionMenuView() {
        super(5);
        getChildren().addAll(valid, info, delete);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");
    }

    private static ImageView button(String path) {
        ImageView iv = Images.width(path, 35);
        iv.setCursor(Cursor.HAND);
        return iv;
    }
}
