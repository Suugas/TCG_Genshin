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

/** Rectangle gris des emplacements vides. */
public class PlaceholderView extends Region {
    public PlaceholderView() {
        setStyle("-fx-background-color: gray; -fx-border-color: red;");
    }
}
