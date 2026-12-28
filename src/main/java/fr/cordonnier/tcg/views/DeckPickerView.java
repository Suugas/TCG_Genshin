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

/** Fenêtre de choix d'un deck. */
public class DeckPickerView extends ScrollPane {
    public final FlowPane catalogue = new FlowPane(200, 15);

    public DeckPickerView() {
        catalogue.setPadding(new Insets(20));
        catalogue.setPrefWrapLength(800);
        catalogue.setAlignment(Pos.CENTER);
        setContent(catalogue);
    }

    public VBox addDeck(String name, List<CharacterList> characters) {
        VBox item = new VBox(5, new DeckView(characters), new Label(name));
        item.setAlignment(Pos.CENTER);
        item.setCursor(Cursor.HAND);
        catalogue.getChildren().add(item);
        return item;
    }
}
