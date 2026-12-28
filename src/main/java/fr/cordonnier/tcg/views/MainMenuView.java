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

/** Menu principal : trois grandes tuiles qui grossissent au survol. */
public class MainMenuView extends GridPane {
    public final Button play = tile("PLAY", "/images/backgrounds/Genshin-Impact-Genius-Invokation-TCG.jpg");
    public final Button customise = tile("CUSTOMISATION", "/images/backgrounds/engine_background.jpg");
    public final Button collection = tile("COLLECTION", "/images/backgrounds/coll_background.jpg");
    private final ColumnConstraints col1 = new ColumnConstraints(), col2 = new ColumnConstraints();
    private final RowConstraints row0 = new RowConstraints(), row1 = new RowConstraints();

    public MainMenuView() {
        setAlignment(Pos.CENTER);
        reset();
        getColumnConstraints().addAll(col1, col2);
        getRowConstraints().addAll(row0, row1);
        hover(customise, 60, 52, 52);
        hover(play, 100, 48, 50);
        hover(collection, 60, 52, 48);
        add(customise, 0, 0);
        add(play, 1, 0, 1, 2);
        add(collection, 0, 1);
    }

    private static Button tile(String text, String path) {
        Button b = new Button(text);
        var stream = MainMenuView.class.getResourceAsStream(path);
        if (stream != null) b.setBackground(new Background(new BackgroundImage(new Image(stream),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                new BackgroundSize(100, 100, true, true, false, true))));
        style(b, 40, "white");
        b.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        return b;
    }

    private static void style(Button b, int size, String color) {
        b.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-cursor: hand;");
    }

    private void hover(Button b, int size, double width, double height) {
        b.setOnMouseEntered(e -> grow(b, size, width, height));
        b.setOnMouseExited(e -> shrink(b));
    }

    private void grow(Button b, int size, double width, double height) {
        style(b, size, "gold");
        col1.setPercentWidth(width);
        col2.setPercentWidth(100 - width);
        row0.setPercentHeight(height);
        row1.setPercentHeight(100 - height);
    }

    private void shrink(Button b) {
        style(b, 40, "white");
        reset();
    }

    private void reset() {
        col1.setPercentWidth(50);
        col2.setPercentWidth(50);
        row0.setPercentHeight(50);
        row1.setPercentHeight(50);
    }
}
