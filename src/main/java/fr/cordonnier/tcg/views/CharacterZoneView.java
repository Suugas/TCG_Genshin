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

public class CharacterZoneView extends HBox {
    public CharacterZoneView(List<CharacterView> characters) {
        super(50);
        setAlignment(Pos.BOTTOM_CENTER);
        getChildren().addAll(characters);
    }
}
