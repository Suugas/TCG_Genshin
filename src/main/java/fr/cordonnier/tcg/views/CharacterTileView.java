package fr.cordonnier.tcg.views;

import fr.cordonnier.tcg.modelsBis.state.*;
import fr.cordonnier.tcg.utils.ImageCache;
import javafx.geometry.*;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.util.*;

/** Personnage d'un deck avec son nom. */
public class CharacterTileView extends VBox {
    public CharacterTileView(CharacterInfo info, double width, boolean outlined) {
        super(5);
        setAlignment(Pos.CENTER);
        setCursor(Cursor.HAND);
        Label name = new Label(info.name);
        if (outlined) name.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        getChildren().addAll(CharacterView.portrait(info.id, width), name);
    }
}
