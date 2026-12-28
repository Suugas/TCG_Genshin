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

/** Écran de customisation. */
public class DeckEditorView extends GridPane {
    public final Button back = new Button("Retour");
    public final VBox deckList = new VBox();
    public final Label deckName = new Label();
    public final HBox characters = new HBox(50);
    public final VBox cards = new VBox(10);

    public DeckEditorView() {
        Image image = ImageCache.getImage("/images/backgrounds/Fungus_Mechanicus_Board.png");
        if (image != null) setBackground(new Background(new BackgroundImage(image, BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, true, true))));
        ColumnConstraints col0 = new ColumnConstraints(), col1 = new ColumnConstraints();
        col0.setPercentWidth(25);
        col1.setPercentWidth(75);
        getColumnConstraints().addAll(col0, col1);
        ScrollPane scroll = new ScrollPane(cards);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        styleBack(false);
        back.setOnMouseEntered(e -> styleBack(true));
        back.setOnMouseExited(e -> styleBack(false));
        Label title = new Label("DECKS");
        title.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");
        add(back, 0, 0);
        add(deckList, 0, 1);
        add(title, 1, 0);
        add(deckName, 1, 0);
        add(characters, 1, 1);
        add(scroll, 1, 2);
    }

    private void styleBack(boolean hover) {
        back.setStyle(hover ? "-fx-font-size: 20px; -fx-text-fill: gold" : "-fx-font-size: 15px; -fx-text-fill: black");
    }

    public static Button createDeckButton() {
        Button b = new Button("Create Deck");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-background-color: lightblue");
        return b;
    }
}
